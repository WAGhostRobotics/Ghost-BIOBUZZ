//package org.firstinspires.ftc.teamcode.teleop;
//
//import static org.firstinspires.ftc.teamcode.components.Constants.gateClose;
//import static org.firstinspires.ftc.teamcode.components.Constants.gateOpen;
//import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A1;
//import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A2;
//import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A3;
//import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B1;
//import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B2;
//import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B3;
//
//
//import com.acmerobotics.dashboard.config.Config;
//import com.arcrobotics.ftclib.gamepad.GamepadEx;
//import com.arcrobotics.ftclib.gamepad.GamepadKeys;
//import com.arcrobotics.ftclib.gamepad.ToggleButtonReader;
//import com.pedropathing.drivetrain.DrivePowers;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.follower.ManualDrive;
//import com.pedropathing.math.Pose;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//
//import org.firstinspires.ftc.teamcode.components.Intake;
//import org.firstinspires.ftc.teamcode.components.Shooter;
//import org.firstinspires.ftc.teamcode.components.ShooterLUT;
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//
//@TeleOp(group = "main", name = "red")
//public class RedMain extends OpMode {
//
//    Intake intake;
//    Shooter shooter;
//    Follower follower;
//    ShooterLUT interpolation;
//    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
//    double P = 0.006,I = 0.00005,D,F = 0.01;
//    Pose robotPose, targetHive;
//    ToggleButtonReader resetPoseButton, gateButton;
//
//    int count;
//    double intakePower, transferPower;
//    boolean gateOpen = false;
//
//
//    @Override
//    public void init() {
//        intake = new Intake(hardwareMap);
//        shooter = new Shooter(hardwareMap);
//        follower = Constants.create(hardwareMap);
//
//        shooter.setGatePos(gateClose);
//
//        resetPoseButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.X);
//        gateButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.A);
//
//        interpolation = new ShooterLUT();
//    }
//
//    @Override
//    public void start() {
//        follower.setPose(cornerPose);
//        follower.update();
//
//        shooter.setHoodPos(0.62);
//
////        shooter.setPIDF(P,I,D,F);
//    }
//
//    @Override
//    public void loop() {
//
//        /// DRIVETRAIN
//
//        robotPose = follower.pose();
//
//        DrivePowers powers = ManualDrive.fieldCentric(
//            -gamepad1.left_stick_y,
//            -gamepad1.left_stick_x,
//            -gamepad1.right_stick_x,
//            follower.pose().heading()
//            );
//
//        follower.manual(powers);
//
////        ManualDrive.driveOrHold(follower, powers);
//
//        if(resetPoseButton.wasJustPressed()) {
//            follower.setPose(cornerPose);
//        }
//        resetPoseButton.readValue();
//        follower.update();
//
//        /// INTAKE
//
//        if(count == 50) {
//            intakePower = intake.automaticIntake();
//            transferPower = intake.automaticTransfer();
//            count = 0;
//        }
//
//        intake.runIntake(intakePower);
//        intake.runTransfer(transferPower);
//
//        count++;
//
//        if(gamepad1.left_trigger> 0.5 && gateOpen) {
//            intake.runIntake(0.8);
//            intake.runTransfer(0.8);
//        }
//
//        /// SHOOTER
//
//        // set target hive
//
//        if(robotPose.y() < 72.000) {
//            if(robotPose.x()<46.75) targetHive = HIVE_A3;
//            else if(robotPose.x()>=46.75 && robotPose.x() <=94.75) targetHive = HIVE_A2;
//            else if(robotPose.x() > 94.75) targetHive = HIVE_A1;
//        } else {
//            if(robotPose.x()<46.75) targetHive = HIVE_B3;
//            else if(robotPose.x() >=46.75 && robotPose.x() <= 94.75) targetHive = HIVE_B2;
//            else if(robotPose.x() > 94.75) targetHive = HIVE_B1;
//        }
//
//        // get target velocity
//
////        double distance = robotPose.distance(targetHive);
////        double targetVelocity = interpolation.getVelocity(distance);
//
//        // get target turret angle and implement method
//
//        if(gamepad1.left_trigger>0.02) {
//            double robotTargetHeading = Math.toDegrees(Math.atan2(targetHive.y() - robotPose.y(),
//                    targetHive.x() - robotPose.x()));   // degrees
//
//            double targetAngle = robotTargetHeading - (Math.toDegrees(robotPose.heading()));
//            targetAngle = ((targetAngle % 360) + 360) % 360;
//
//            double turret1Pos = (-0.00224444*targetAngle) + 0.9044;
//
//            shooter.setTurret1Pos(turret1Pos);
//            shooter.setTurret2Pos(turret1Pos);
//            shooter.setTurret3Pos(1-turret1Pos);
//
//
//            shooter.setFlywheelSpeed(1);
//
//        } else {
//            shooter.setTurret1Pos(shooter.getTurret1Pos());
//            shooter.setTurret2Pos(shooter.getTurret1Pos());
//            shooter.setTurret3Pos(1-shooter.getTurret1Pos());
//            shooter.setFlywheelSpeed(0);
//        }
//
//        if(gateButton.wasJustPressed()) {
//            if(gateOpen) {
//                shooter.setGatePos(gateClose);
//                gateOpen = false;
//
//            } else {
//                shooter.setGatePos(0.4); // open
//                gateOpen = true;
//            }
//        }
//
//        gateButton.readValue();
//
//        double currentVel = shooter.getCurrentVelocity();
//
//
////        telemetry.addData("target velocity:", targetVelocity);
//        telemetry.addData("current velocity: ", currentVel);
//        telemetry.addData("error: ", shooter.getFlywheelError());
//        telemetry.addData("power", shooter.getFlywheelPower());
//        telemetry.addData("intake speed: ", intake.getIntakePower());
//        telemetry.addData("transfer power: ", intake.getTransferPower());
//        telemetry.addData("gate pos: ", shooter.getGatePos());
//
//        telemetry.addData("one ball: ", intake.detectFirstBall());
//        telemetry.addData("two ball: ", intake.detectSecondBall());
//        telemetry.addData("three ball: ", intake.detectThirdBall());
//        telemetry.addData("four ball: ", intake.detectFourthBall());
//        telemetry.addData("turret 1 pos: ", shooter.getTurret1Pos());
//        telemetry.addData("turret 2 pos: ", shooter.getTurret2Pos());
//        telemetry.addData("turret 3 pos: ", shooter.getTurret3Pos());
//        telemetry.addData("robot target heading ", shooter.getRobotTargetHeading());
//        telemetry.addData("turret target angle: ", shooter.getTurretAngle());
//        telemetry.addData("target turret position: ", shooter.getTargetTurretPos());
//        telemetry.addData("robot heading: ", Math.toDegrees(robotPose.heading()));
//
//        telemetry.update();
//
//    }
//}
