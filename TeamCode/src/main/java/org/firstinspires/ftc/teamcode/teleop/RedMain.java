package org.firstinspires.ftc.teamcode.teleop;

import static org.firstinspires.ftc.teamcode.components.Constants.gateClose;
import static org.firstinspires.ftc.teamcode.components.Constants.intakeSpeed;
import static org.firstinspires.ftc.teamcode.components.Constants.transferSpeed;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Intake;
import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(group = "main", name = "red")
public class RedMain extends OpMode {

    Intake intake;
    Shooter shooter;
    Follower follower;

    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));

    Pose robotPose;

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        follower = Constants.create(hardwareMap);

        shooter.setGatePos(gateClose);
    }

    @Override
    public void start() {
        follower.setPose(cornerPose);
        follower.update();
    }

    @Override
    public void loop() {

        robotPose = follower.pose();

        DrivePowers powers = ManualDrive.fieldCentric(
            -gamepad1.left_stick_y,
            -gamepad1.left_stick_x,
            -gamepad1.right_stick_x,
            follower.pose().heading()
            );

        follower.manual(powers);

//        ManualDrive.driveOrHold(follower, powers);
        follower.update();

        intake.automaticIntake(intakeSpeed, transferSpeed);

            shooter.setTargetHive(robotPose.x(), robotPose.y());
            shooter.rotateTurret(robotPose.x(), robotPose.y(), robotPose.heading());





        telemetry.addData("one ball: ", intake.detectFirstBall());
        telemetry.addData("two ball: ", intake.detectSecondBall());
        telemetry.addData("three ball: ", intake.detectThirdBall());
        telemetry.addData("four ball: ", intake.detectFourthBall());
        telemetry.addData("intake speed", intake.getIntakePower());
        telemetry.addData("turret 1 pos: ", shooter.getTurret1Pos());
        telemetry.addData("turret 2 pos: ", shooter.getTurret2Pos());
        telemetry.addData("turret 3 pos: ", shooter.getTurret3Pos());
        telemetry.addData("robot target heading ", shooter.getRobotTargetHeading());
        telemetry.addData("turret target angle: ", shooter.getTurretAngle());
        telemetry.addData("target turret position: ", shooter.getTargetTurretPos());
        telemetry.addData("robot heading: ", Math.toDegrees(robotPose.heading()));
        telemetry.update();

    }
}
