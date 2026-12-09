package org.firstinspires.ftc.teamcode.teleop;

import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A3;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B3;
import static org.firstinspires.ftc.teamcode.core.Tomago.follower;

import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;
import com.arcrobotics.ftclib.gamepad.ToggleButtonReader;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.components.Intake;
import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.components.ShooterLUT;
import org.firstinspires.ftc.teamcode.core.Tomago;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class Main extends OpMode {

    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    Pose robotPose;
    ToggleButtonReader resetHeadingButton, flowerButton, resetIntakeButton;
    int[] total = new int[4];
    double[] average = new double[4];
    boolean[] result = new boolean[4];
    int sensorReadingCount = 0;
    ElapsedTime distanceSensorTimer, gateOpenTimer, outtakeTimer;
    double intakeSpeed, transferSpeed;
    boolean isFlowerUp = true;
    double distance, targetVelocity;
    boolean flywheelReady = false;   // set once the error first drops to <= 20, cleared by X
    enum ShotState { IDLE, SPINNING_UP, GATE_OPENING, FEEDING }
    ShotState shotState = ShotState.IDLE;

    @Override
    public void init() {

        Tomago.init(hardwareMap);

        resetHeadingButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.B);
        flowerButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.RIGHT_BUMPER);
        resetIntakeButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.X);


        distanceSensorTimer = new ElapsedTime();
        gateOpenTimer = new ElapsedTime();
        outtakeTimer = new ElapsedTime();
    }

    @Override
    public void start() {
        follower.setPose(cornerPose);
        follower.update();

        distanceSensorTimer.reset();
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

        robotPose = follower.pose();

        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                follower.pose().heading()
        );

        follower.manual(powers);

        if (resetHeadingButton.wasJustPressed()) {
            follower.setPose(cornerPose);
        }
        resetHeadingButton.readValue();
        follower.update();

        /**
         * this is the code for the intake of the robot.
         * it takes the average sensor readings every 30 milliseconds
         * and gives the intake and transfer speeds based on the switch cases
         * in the intake class.
         */

        if (Tomago.intake.detectFirstBall()) {
            total[0] += 1;
        }
        if (Tomago.intake.detectSecondBall()) {
            total[1] += 1;
        }
        if (Tomago.intake.detectThirdBall()) {
            total[2] += 1;
        }
        if (Tomago.intake.detectFourthBall()) {
            total[3] += 1;
        }
        sensorReadingCount++;

        if (distanceSensorTimer.milliseconds() >= 30) {
            for (int i = 0; i < 4; i++) {
                average[i] = (double) total[i] / sensorReadingCount;

                result[i] = average[i] >= 0.5;
            }

            intakeSpeed = Tomago.intake.automaticIntake(result);
            transferSpeed = Tomago.intake.automaticTransfer(result);

            for (int i = 0; i < 4; i++) {
                total[i] = 0;
            }
            sensorReadingCount = 0;
            distanceSensorTimer.reset();
        }

        Tomago.intake.runIntake(intakeSpeed);
        Tomago.intake.runTransfer(transferSpeed);

        /**
         * this is a continuation of the intake code but adds fail-safe which
         * override the logic above.
         *
         * left trigger makes the intake spin in the opposite direction if we
         * intake something that we were not supposed to.
         */

        if (gamepad1.left_trigger > 0.02) {
            outtakeTimer.reset();

            if(outtakeTimer.milliseconds() < 600) {
                Tomago.intake.runIntake(-0.8);
                Tomago.intake.runTransfer(0);
            }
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


        // From IDLE, start aiming + spin-up as soon as there is at least 1 ball.
        // The shooting button is only used to open the gate.
        if (shotState == ShotState.IDLE && ballPresent) {
            shotState = ShotState.SPINNING_UP;
        }

        // While a shot is active, keep aiming and keep the flywheel PID running EVERY loop,
        // even after balls start leaving.

        if (shotState != ShotState.IDLE) {

            /** first set up the target turret angle and the target velocity */

            Tomago.shooter.setTargetHive(follower.pose().x(), follower.pose().y());

            distance = robotPose.distance(Tomago.shooter.getTargetHive());
            targetVelocity = Tomago.interpolation.getVelocity(distance);
            Tomago.shooter.setTargetVelocity(targetVelocity);

            /** then implement the methods to run flywheel*/

            Tomago.shooter.flywheelUpdate();
        }

        /**
         * Shot sequence:
         *   SPINNING_UP  -> flywheel ready (error reached <= 20 once) && shooting button pressed: open gate, start gate timer
         *   GATE_OPENING -> after 500 ms the gate is fully open
         *   FEEDING      -> intake + transfer push balls into the shooter
         * X (any time during a shot) cancels/finishes: gate closes, flywheel stops,
         * intake goes back to automatic mode, turret stops aiming.
         */
        // Check the error until it first drops to <= 20; from then on the flywheel
        // counts as ready (even if the speed wobbles a little) until X is pressed.
        if (shotState == ShotState.SPINNING_UP && Math.abs(Tomago.shooter.getFlywheelError()) <= 20) {
            flywheelReady = true;
        }

        switch (shotState) {
            case SPINNING_UP:
                if (flywheelReady && gamepad1.right_trigger > 0.02) {
                    Tomago.shooter.setOpenGate();
                    Tomago.shooter.rotateTurret(follower.pose().x(), follower.pose().y(), follower.pose().heading());
                    gateOpenTimer.reset();          // reset ONCE, when the gate opens
                    shotState = ShotState.GATE_OPENING;
                }
                break;
            case GATE_OPENING:
                if (gateOpenTimer.milliseconds() > 500) shotState = ShotState.FEEDING;
                break;
            case FEEDING:
                Tomago.intake.runIntake(0.63);
                Tomago.intake.runTransfer(0.63);
                break;
            default:
                break;
        }

        if (shotState != ShotState.IDLE && resetIntakeButton.wasJustPressed()) {
            Tomago.intake.runIntake(intakeSpeed);
            Tomago.intake.runTransfer(transferSpeed);
            Tomago.shooter.setCloseGate();
            Tomago. shooter.setFlywheelSpeed(0);
            shotState = ShotState.IDLE;         // back to idle; turret holds its last position
            flywheelReady = false;
        }

        resetIntakeButton.readValue();


        telemetry.addData("robot distance", distance);
        telemetry.addData("target velocity: ", targetVelocity);
        telemetry.addData("current velocity:", Tomago.shooter.getCurrentVelocity());
        telemetry.addData("error", Tomago.shooter.getFlywheelError());

        telemetry.addData("gate timer: ", gateOpenTimer.milliseconds());

        telemetry.addData("gate pos: ", Tomago.shooter.getGatePos());
        telemetry.addData("shot state", shotState);
        telemetry.addData("flywheel ready", flywheelReady);
        telemetry.update();
        }
    }
