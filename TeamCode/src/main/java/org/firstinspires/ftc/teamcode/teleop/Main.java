package org.firstinspires.ftc.teamcode.teleop;

import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A3;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B3;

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
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class Main extends OpMode {
    Follower follower;
    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    Pose robotPose;
    ToggleButtonReader resetHeadingButton, flowerButton;
    ShooterLUT interpolation;

    int [] total = new int[4];
    double [] average = new double[4];
    boolean [] result = new boolean [4];
    int sensorReadingCount = 0;
    ElapsedTime distanceSensorTimer, gateOpenTimer, shootTimer;
    Intake intake;
    double intakeSpeed, transferSpeed;
    Shooter shooter;
    Pose targetHive;
    double P = 0.004,I = 0.00005,D=0,F = 0.01;
    boolean isFlowerUp = true;

    double distance, targetVelocity;

    boolean readyToShoot = false;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        resetHeadingButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.B);
        flowerButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.RIGHT_BUMPER);
        distanceSensorTimer = new ElapsedTime();
        gateOpenTimer = new ElapsedTime();
        shootTimer = new ElapsedTime();
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        interpolation = new ShooterLUT();

        intake.setFlowerUp();
    }

    @Override
    public void start() {
        follower.setPose(cornerPose);
        follower.update();

        distanceSensorTimer.reset();

        shooter.setPIDF(P,I,D,F);
        shooter.setCloseGate();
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

        if(resetHeadingButton.wasJustPressed()) {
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

        if(intake.detectFirstBall()) {
            total[0] += 1;
        } if(intake.detectSecondBall()) {
            total[1] += 1;
        } if(intake.detectThirdBall()) {
            total[2] += 1;
        } if(intake.detectFourthBall()) {
            total[3] += 1;
        }
        sensorReadingCount ++;

        if(distanceSensorTimer.milliseconds() >= 30) {
            for(int i = 0; i < 4; i++) {
                average[i] = (double) total[i]/sensorReadingCount;

                result[i] = average[i] >= 0.5;
            }

            intakeSpeed = intake.automaticIntake(result);
            transferSpeed = intake.automaticTransfer(result);

            for(int i = 0; i < 4; i++) {
                total[i] = 0;
            }
            sensorReadingCount = 0;
            distanceSensorTimer.reset();
        }

        intake.runIntake(intakeSpeed);
        intake.runTransfer(transferSpeed);

        /**
         * this is a continuation of the intake code but adds fail-safe which
         * override the logic above.
         *
         * left trigger makes the intake spin in the opposite direction if we
         * intake something that we were not supposed to.
         */

        if(gamepad1.left_trigger > 0.02) {
            intake.runIntake(-0.8);
            intake.runTransfer(0);
        }

        if(flowerButton.wasJustPressed()) {
            if(isFlowerUp) {
                intake.setFlowerDown();
                isFlowerUp = false;
            } else {
                intake.setFlowerUp();
                isFlowerUp = true;
            }
        }

        flowerButton.readValue();

        /**
         * this is the code for the shooter. The logic is that when there are
         * 4 balls in the shooter, the turret will automatically align with
         * the goal the flywheel will start to spin. then, the driver has to
         * push a button to open the servo gate. after 20 milliseconds,
         * the intake and transfer will start to run and will run for 1 second.
         *
         * after that timer is over, the intake will return back to its automatic intake version
         */

        if(intake.intakeFull()) {

            /** first set up the target turret angle and the target velocity */

            if(robotPose.y() < 72.000) {
                if(robotPose.x()<46.75) targetHive = HIVE_A3;
                else if(robotPose.x()>=46.75 && robotPose.x() <=94.75) targetHive = HIVE_A2;
                else if(robotPose.x() > 94.75) targetHive = HIVE_A1;
            } else {
                if(robotPose.x()<46.75) targetHive = HIVE_B3;
                else if(robotPose.x() >=46.75 && robotPose.x() <= 94.75) targetHive = HIVE_B2;
                else if(robotPose.x() > 94.75) targetHive = HIVE_B1;
            }

            distance = robotPose.distance(targetHive);
            targetVelocity = interpolation.getVelocity(distance);
            shooter.setTargetVelocity(targetVelocity);

            /** then implement the methods to run the turret and flywheel*/

            double robotTargetHeading = Math.toDegrees(Math.atan2(targetHive.y() - robotPose.y(),
                    targetHive.x() - robotPose.x()));   // degrees

            double targetAngle = robotTargetHeading - (Math.toDegrees(robotPose.heading()));
            targetAngle = ((targetAngle % 360) + 360) % 360;

            double turret1Pos = (-0.00224444*targetAngle) + 0.9044;

            shooter.setTurret1Pos(turret1Pos);
            shooter.setTurret2Pos(turret1Pos);
            shooter.setTurret3Pos(1-turret1Pos);

            shooter.flywheelUpdate();

            /**
             * now when the flywheel gets to a good error, the gate is going to
             * open and a gate open timer is going to start. When that gate open
             * timer is past 500 ms, we know the gate is fully open and the
             * intake and transfer can run to load the balls into the shooter.
             *
             * now after the shoot time of about 2500ms is done, the intake and
             * transfer go back to their original function, the gate closes,
             * the flywheel power is 0, and the turret stops aiming.
             */


            if(shooter.getFlywheelError() <= 20) {
                readyToShoot = true;
            }


            if (readyToShoot) {
                shooter.setOpenGate();

                gateOpenTimer.reset();
                shootTimer.reset();

                if(gateOpenTimer.milliseconds() > 500) {
                    intake.runIntake(0.8);
                    intake.runTransfer(0.8);
                    if(shootTimer.milliseconds()>2500) {
                        intake.runIntake(intakeSpeed);
                        intake.runTransfer(transferSpeed);
                        shooter.setCloseGate();
                        shooter.setFlywheelSpeed(0);
                        readyToShoot = false;

                        shooter.setTurret1Pos(shooter.getTurret1Pos());
                        shooter.setTurret2Pos(shooter.getTurret1Pos());
                        shooter.setTurret3Pos(1-shooter.getTurret1Pos());
                    }
                }
            }
        }
            telemetry.addData("robot distance", distance);
            telemetry.addData("target velocity: ", targetVelocity);
            telemetry.addData("current velocity:", shooter.getCurrentVelocity());
            telemetry.addData("error", shooter.getFlywheelError());

            telemetry.addData("shooter timer: ", shootTimer.milliseconds());
            telemetry.addData("gate timer: ", gateOpenTimer.milliseconds());

            telemetry.addData("gate pos: ", shooter.getGatePos());
            telemetry.update();
    }
}
