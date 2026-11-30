package org.firstinspires.ftc.teamcode.teleop;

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

    Pose robotPose;

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        follower = Constants.create(hardwareMap);
    }

    @Override
    public void start() {

    }

    @Override
    public void loop() {

        robotPose = follower.pose();

        DrivePowers powers = ManualDrive.fieldCentric(
            -gamepad1.left_stick_x,
            gamepad1.left_stick_y,
            -gamepad1.right_stick_x,
            follower.pose().heading()
    );

        follower.manual(powers);
        follower.update();

        if(gamepad1.right_trigger > 0.02) {
            intake.runIntake(intakeSpeed);
        } else {
            intake.runIntake(0);
        }

        if(gamepad1.right_trigger > 0.02 && gamepad1.left_trigger > 0.02) {
            intake.runTransfer(transferSpeed);
        } else {
            intake.runTransfer(0);
        }

    }
}
