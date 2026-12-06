package org.firstinspires.ftc.teamcode.testingV2;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Intake;
import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config
@TeleOp(group = "testing", name = "Interpolation test")
public class InterpolationTest extends OpMode {

    Shooter s;
    Intake intake;
    public static double p,i,d,f, targetVelocity;
    public double currentVelocity;
    public static double hoodPos, intakeSpd, transferSpd;

    public static boolean gateOpen = false;

    Follower follower;

    Pose robotPose;

    // hood pos 0.622

    @Override
    public void init() {
        s = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        targetVelocity = 0;
        intakeSpd = 0;
        transferSpd = 0;

        follower = Constants.create(hardwareMap);

    }

    @Override
    public void loop() {

        robotPose = follower.pose();

        if(gateOpen) {
            s.setGatePos(0.4);
        }
        if(!gateOpen) {
            s.setGatePos(0.7);
        }

        s.setHoodPos(hoodPos);

        if(gamepad1.right_trigger > 0.02) {
            intake.runTransfer(transferSpd);
        } else {
            intake.runTransfer(0);
        }

        if(gamepad1.left_trigger > 0.02) {
            intake.runIntake(intakeSpd);
        } else {
            intake.runIntake(0);
        }



        s.setPIDF(p,i,d,f);
        s.setTargetVelocity(targetVelocity);
        currentVelocity = s.getCurrentVelocity();
        s.flywheelUpdate();

        telemetry.addData("P: ", p);
        telemetry.addData("I: ", i);
        telemetry.addData("D: ", d);
        telemetry.addData("F: ", f);
        telemetry.addData("target velocity:", targetVelocity);
        telemetry.addData("current velocity:", currentVelocity);
        telemetry.addData("error: ", s.getFlywheelError());
        telemetry.addData("power", s.getFlywheelPower());
        telemetry.addData("intake speed: ", intake.getIntakePower());
        telemetry.addData("transfer power: ", intake.getTransferPower());
        telemetry.addData("gate pos: ", s.getGatePos());
        telemetry.addData("hood pos: ", s.getHoodPos());

        telemetry.update();

    }
}
