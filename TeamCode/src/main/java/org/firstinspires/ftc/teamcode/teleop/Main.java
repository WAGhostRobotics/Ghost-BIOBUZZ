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

import org.firstinspires.ftc.teamcode.components.Prism.Color;
import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp
public class Main extends OpMode {


    /**
     * things to change within the opmode:
     * for the automatic intake, instead of reading a value every 30 ms,
     * and averaging about the values, just read the value every 30 ms
     * and if 3 consecutive values are true, then there is a ball
     * present and if not, then there is not a ball present.
     * <p>
     * we had a problem that everytime the gate would be open because there are 4 balls and the
     * robot would hit something the first ball would get into the shooter and shoot. So to not do that,
     * some of my ideas are that I break the intake and transfer motor if there is no power, or put
     * negative power on the transfer and intake if they are not running(another team did this,
     * and it ended up burning their motors)
     * <p>
     * the third thing that I want to implement is the offsets in the turret backlash,
     * this is a constant that is added/substracted to the position of the turret
     * servos to strain the servos a little bit and decrease the amount of backlash that we have
     * on the turret
     * <p>
     * the fourth thing that I want to implement is using the camera
     * for relocalization rather than odo
     * <p>
     * the fifth thing I want to implement is a cascading pid controller on the shooter
     * or implementing a p + bang bang controller on the shooter
     * <p>
     * the sixth thing that I want to implement is the turret smoothness... i dont really know how Im going to do that
     * <p>
     * the seventh thing that I want to implement is sensing a voltage drop and changing velocities based on that
     * <p>
     * the eighth thing that I want to implement is putting the colors the right way, transfering auto positions from auto to teleop
     * <p>
     * the ninth thing that I want to implement is shooting on the move
     */

    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    Pose robotPose;

    ToggleButtonReader resetHeadingButton, flowerButton, resetIntakeButton, reverseIntakeButton;

    int ballCount = 0;

    ElapsedTime sensorSampleTimer, gateOpenTimer, fourBallTimer, reverseIntakeTimer, telemetryTimer;

    double intakeSpeed, transferSpeed;
    boolean isFlowerUp = true;
    boolean reversingIntake = false;

    double distance, targetVelocity;
    boolean gateOpened = false;
    boolean fourBallDetected = false;

    ShotState shotState = ShotState.IDLE;

    enum ShotState {IDLE, SPINNING_UP, GATE_OPENING, FEEDING}

    static final double FOUR_BALL_GATE_DELAY_MS = 100;
    static final double GATE_OPEN_DELAY_MS = 100;
    static final double REVERSE_INTAKE_MS = 40;

    @Override
    public void init() {
        Tomago.init(hardwareMap);

        GamepadEx driverPad = new GamepadEx(gamepad1);
        resetHeadingButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.START);
        flowerButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.RIGHT_BUMPER);
        resetIntakeButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.X);
        reverseIntakeButton = new ToggleButtonReader(driverPad, GamepadKeys.Button.A);

        sensorSampleTimer = new ElapsedTime();
        gateOpenTimer = new ElapsedTime();
        fourBallTimer = new ElapsedTime();
        reverseIntakeTimer = new ElapsedTime();
        telemetryTimer = new ElapsedTime();
    }

    @Override
    public void start() {
        sensorSampleTimer.reset();
        telemetryTimer.reset();

        Tomago.shooter.setCloseGate();
        Tomago.intake.setFlowerUp();
        Tomago.shooter.setHoodPos(0.57);

        Tomago.intake.setPrismColor(Color.WHITE);

        Tomago.follower.setPose(cornerPose);
        Tomago.follower.update();
    }

    @Override
    public void loop() {
        // 1. Drivetrain & Odometry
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

        // 2. Intake Sensor Sampling (every 30 ms)
        if (sensorSampleTimer.milliseconds() >= 30) {
            ballCount = Tomago.intake.updateBallCount();
            sensorSampleTimer.reset();

            switch (ballCount) {
                case 0: // No balls
                    intakeSpeed = 0.8;
                    transferSpeed = 0.8;
                    Tomago.intake.setPrismColor(Color.WHITE);
                    break;
                case 1:
                    intakeSpeed = 0.8;
                    transferSpeed = 0;
                    Tomago.intake.setPrismColor(Color.RED);
                    break;
                case 2:
                    intakeSpeed = 0.8;
                    transferSpeed = 0;
                    Tomago.intake.setPrismColor(Color.YELLOW);
                    break;
                case 3:
                    intakeSpeed = 0.8;
                    transferSpeed = 0;
                    Tomago.intake.setPrismColor(Color.GREEN);
                    break;
                case 4: // Full
                    intakeSpeed = 0;
                    transferSpeed = 0;
                    Tomago.intake.setPrismColor(Color.BLUE);
                    break;
            }

            // 3. Intake Overrides (40ms Intake Reverse on A & Flower Toggle)
            if (reverseIntakeButton.wasJustPressed()) {
                reverseIntakeTimer.reset();
                reversingIntake = true;
            }
            reverseIntakeButton.readValue();

            if (reversingIntake && reverseIntakeTimer.milliseconds() >= REVERSE_INTAKE_MS) {
                reversingIntake = false;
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

            // 4. Shooter & Gate State Machine
            if (shotState == ShotState.IDLE && ballCount > 0) {
                shotState = ShotState.SPINNING_UP;
            }

            if (shotState != ShotState.IDLE) {
                Tomago.shooter.setTargetHive(robotPose.x(), robotPose.y());
                distance = robotPose.distance(Tomago.shooter.getTargetHive());
                targetVelocity = Tomago.interpolation.getVelocity(distance);
                Tomago.shooter.setTargetVelocity(targetVelocity);
                Tomago.shooter.flywheelUpdate();

                // Pre-aim continuously while spinning up; freeze angle once feeding begins
                if (shotState == ShotState.SPINNING_UP || shotState == ShotState.GATE_OPENING) {
                    Tomago.shooter.rotateTurret(robotPose.x(), robotPose.y(), robotPose.heading());
                }
            }

            // Start timer as soon as 4 balls are detected, then open the gate
            if (ballCount == 4 && !fourBallDetected && shotState != ShotState.IDLE) {
                fourBallDetected = true;
                fourBallTimer.reset();
            }

            if (fourBallDetected && !gateOpened && fourBallTimer.milliseconds() >= FOUR_BALL_GATE_DELAY_MS) {
                Tomago.shooter.setOpenGate();
                gateOpened = true;
            }

            boolean triggerPressed = gamepad1.right_trigger > 0.02;
            boolean errorReady = Math.abs(Tomago.shooter.getFlywheelError()) < 20;

            switch (shotState) {
                case SPINNING_UP:
                    if (triggerPressed && errorReady) {
                        if (gateOpened) {
                            // Gate is already open -> shoot immediately
                            shotState = ShotState.FEEDING;
                        } else {
                            // Gate not open yet -> open gate and wait 100ms
                            Tomago.shooter.setOpenGate();
                            gateOpened = true;
                            gateOpenTimer.reset();
                            shotState = ShotState.GATE_OPENING;
                        }
                    }
                    break;

                case GATE_OPENING:
                    if (gateOpenTimer.milliseconds() >= GATE_OPEN_DELAY_MS) {
                        shotState = ShotState.FEEDING;
                    }
                    break;

                case FEEDING:
                    // Handled in unified intake/transfer block below
                    break;
            }

            // Reset shooter state
            if (shotState != ShotState.IDLE && resetIntakeButton.wasJustPressed()) {
                Tomago.shooter.setCloseGate();
                gateOpened = false;
                fourBallDetected = false;
                Tomago.shooter.setFlywheelSpeed(0.7);
                Tomago.shooter.resetPID();
                shotState = ShotState.IDLE;
                Tomago.shooter.resetTurretSmoothing();
            }
            resetIntakeButton.readValue();

            // 5. Single Unified Motor Write for Intake & Transfer
            if (gamepad1.left_trigger > 0.02) {
                // Left trigger held -> reverse both intake and transfer
                Tomago.intake.runIntake(-0.8);
                Tomago.intake.runTransfer(-0.8);
            } else if (reversingIntake) {
                // Button A pressed -> reverse intake only for 40ms
                Tomago.intake.runIntake(-0.8);
                Tomago.intake.runTransfer(transferSpeed);
            } else if (shotState == ShotState.FEEDING) {
                double feedSpeed = (distance > 45) ? 0.5 : 0.66;
                Tomago.intake.runIntake(feedSpeed + 2);
                Tomago.intake.runTransfer(feedSpeed);
            } else {
                Tomago.intake.runIntake(intakeSpeed);
                Tomago.intake.runTransfer(transferSpeed);
            }

            // 6. Throttled Telemetry (10 Hz)
            if (telemetryTimer.milliseconds() >= 100) {
                telemetry.addData("ball count", ballCount);
                telemetry.addData("robot distance", distance);
                telemetry.addData("target velocity", targetVelocity);
                telemetry.addData("current velocity", Tomago.shooter.getCurrentVelocity());
                telemetry.addData("error", Tomago.shooter.getFlywheelError());
                telemetry.addData("gate opened", gateOpened);
                telemetry.addData("gate timer", gateOpenTimer.milliseconds());
                telemetry.addData("shot state", shotState);
                telemetry.update();
                telemetryTimer.reset();
            }
        }
    }
}