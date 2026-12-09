package org.firstinspires.ftc.teamcode.teleop;

import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;
import com.arcrobotics.ftclib.gamepad.ToggleButtonReader;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp
public class Main extends OpMode {

    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    Pose robotPose;

    ToggleButtonReader resetHeadingButton, flowerButton, resetIntakeButton, outtakeButton;

    int[] total = new int[4];
    boolean[] result = new boolean[4];
    int sensorReadingCount = 0;

    ElapsedTime distanceSensorTimer, sensorSampleTimer, gateOpenTimer, outtakeTimer, aimTimer, telemetryTimer;

    double intakeSpeed, transferSpeed;
    boolean isFlowerUp = true;
    boolean outtaking = false;

    double distance, targetVelocity;
    boolean flywheelReady = false;

    ShotState shotState = ShotState.IDLE;

    enum ShotState {IDLE, SPINNING_UP, AIMING, GATE_OPENING, FEEDING}

    static final double TURRET_SETTLE_MS = 400;

    @Override
    public void init() {

        Tomago.init(hardwareMap);

        GamepadEx driverPad = new GamepadEx(gamepad1);
        resetHeadingButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.B);
        flowerButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.RIGHT_BUMPER);
        resetIntakeButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.X);
        outtakeButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.LEFT_BUMPER);

        distanceSensorTimer = new ElapsedTime();
        sensorSampleTimer = new ElapsedTime();
        gateOpenTimer = new ElapsedTime();
        outtakeTimer = new ElapsedTime();
        aimTimer = new ElapsedTime();
        telemetryTimer = new ElapsedTime();
    }

    @Override
    public void start() {
        Tomago.follower.setPose(cornerPose);
        Tomago.follower.update();

        distanceSensorTimer.reset();
        sensorSampleTimer.reset();
        telemetryTimer.reset();

        Tomago.shooter.setCloseGate();
        Tomago.intake.setFlowerUp();
        Tomago.shooter.setHoodPos(0.62);
    }

    @Override
    public void loop() {

        /**
         * this is the code for the drivetrain for the robot.
         * this includes the setting the position of the robot to a variable,
         * drivetrain control, and a pose resetting button with resets the
         * robot's odometry with the corner pose
         */

        if (resetHeadingButton.wasJustPressed()) {
            Tomago.follower.setPose(cornerPose);
        }
        resetHeadingButton.readValue();

        robotPose = Tomago.follower.pose();

        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                robotPose.heading()
        );
        Tomago.follower.manual(powers);
        Tomago.follower.update();

        /**
         * this is the code for the intake of the robot.
         * it takes the average sensor readings every 30 milliseconds
         * and gives the intake and transfer speeds based on the switch cases
         * in the intake class.
         */

        if (sensorSampleTimer.milliseconds() >= 10) {
            if (Tomago.intake.detectFirstBall()) total[0]++;
            if (Tomago.intake.detectSecondBall()) total[1]++;
            if (Tomago.intake.detectThirdBall()) total[2]++;
            if (Tomago.intake.detectFourthBall()) total[3]++;
            sensorReadingCount++;
            sensorSampleTimer.reset();
        }

        if (distanceSensorTimer.milliseconds() >= 30 && sensorReadingCount > 0) {
            for (int i = 0; i < 4; i++) {
                result[i] = ((double) total[i] / sensorReadingCount) >= 0.5;
                total[i] = 0;
            }
            intakeSpeed = Tomago.intake.automaticIntake(result);
            transferSpeed = Tomago.intake.automaticTransfer(result);

            sensorReadingCount = 0;
            distanceSensorTimer.reset();
        }

        /**
         * this is a continuation of the intake code but adds fail-safe which
         * override the logic above.
         *
         * left trigger makes the intake spin in the opposite direction if we
         * intake something that we were not supposed to.
         */

        if (outtakeButton.wasJustPressed()) {
            outtakeTimer.reset();
            outtaking = true;
        }
        outtakeButton.readValue();

        if (outtaking && outtakeTimer.milliseconds() >= 600) {
            outtaking = false;
        }

        if (flowerButton.wasJustPressed()) {
            if (isFlowerUp) {
                Tomago.intake.setFlowerDown();
                isFlowerUp = false;
            } else {
                Tomago.intake.setFlowerUp();
                isFlowerUp = true;
            }
        }
        flowerButton.readValue();

        /**
         * this is the code for the shooter. The logic is that when there is
         * 1 ball in the shooter, the turret will automatically align with
         * the goal the flywheel will start to spin. then, the driver has to
         * push a button to open the servo gate. Only if the flywheel error is under 20
         * and the openServoGate is pushed, will the gate open. after 500 milliseconds of the gate opening,
         * the intake and transfer will start to run and will run indefinitely.
         *
         * after restart button is pressed, the intake will return back to its
         * automatic intake version, the gate will close, the flywheel power will be 0,
         * and the turret will not be aiming. The shooter is then back in its idle
         * state, so it starts aiming again as soon as there is at least 1 ball.
         */

        boolean ballPresent = result[0] || result[1] || result[2] || result[3];

        if (shotState == ShotState.IDLE && ballPresent) {
            shotState = ShotState.SPINNING_UP;
        }

        if (shotState != ShotState.IDLE) {
            Tomago.shooter.setTargetHive(robotPose.x(), robotPose.y());
            distance = robotPose.distance(Tomago.shooter.getTargetHive());
            targetVelocity = Tomago.interpolation.getVelocity(distance);
            Tomago.shooter.setTargetVelocity(targetVelocity);
            Tomago.shooter.flywheelUpdate();

            // Pre-aim continuously while spinning up and aiming; freeze angle once gate opens
            if (shotState == ShotState.SPINNING_UP || shotState == ShotState.AIMING) {
                Tomago.shooter.rotateTurret(robotPose.x(), robotPose.y(), robotPose.heading());
            }
        }

        if (shotState == ShotState.SPINNING_UP && Math.abs(Tomago.shooter.getFlywheelError()) <= 20) {
            flywheelReady = true;
        }

        switch (shotState) {
            case SPINNING_UP:
                if (flywheelReady && gamepad1.right_trigger > 0.02) {
                    aimTimer.reset();
                    shotState = ShotState.AIMING;
                }
                break;

            case AIMING:
                if (aimTimer.milliseconds() > TURRET_SETTLE_MS) {
                    Tomago.shooter.setOpenGate();
                    gateOpenTimer.reset();
                    shotState = ShotState.GATE_OPENING;
                }
                break;

            case GATE_OPENING:
                // Wait 300 ms after setting gate to open so the servo reaches its open position
                if (gateOpenTimer.milliseconds() > 300) {
                    shotState = ShotState.FEEDING;
                }
                break;

            case FEEDING:
                // Handled in unified intake/transfer block below
                break;
        }

        if (shotState != ShotState.IDLE && resetIntakeButton.wasJustPressed()) {
            Tomago.shooter.setCloseGate();
            Tomago.shooter.setFlywheelSpeed(0);
            Tomago.shooter.resetPID();
            shotState = ShotState.IDLE;
            flywheelReady = false;
            Tomago.shooter.resetTurretSmoothing();
        }
        resetIntakeButton.readValue();

        // 5. Single Unified Motor Write for Intake & Transfer
        if (outtaking) {
            Tomago.intake.runIntake(-0.8);
            Tomago.intake.runTransfer(0);
        } else if (shotState == ShotState.FEEDING) {
            Tomago.intake.runIntake(0.63);
            Tomago.intake.runTransfer(0.63);
        } else {
            Tomago.intake.runIntake(intakeSpeed);
            Tomago.intake.runTransfer(transferSpeed);
        }

        // 6. Throttled Telemetry (10 Hz)
        if (telemetryTimer.milliseconds() >= 100) {
            telemetry.addData("robot distance", distance);
            telemetry.addData("target velocity: ", targetVelocity);
            telemetry.addData("current velocity:", Tomago.shooter.getCurrentVelocity());
            telemetry.addData("error", Tomago.shooter.getFlywheelError());
            telemetry.addData("gate timer: ", gateOpenTimer.milliseconds());
            telemetry.addData("gate pos: ", Tomago.shooter.getGatePos());
            telemetry.addData("shot state", shotState);
            telemetry.addData("flywheel ready", flywheelReady);
            telemetry.update();
            telemetryTimer.reset();
        }
    }
}
