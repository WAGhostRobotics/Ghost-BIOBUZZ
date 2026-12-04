package org.firstinspires.ftc.teamcode.testingV2;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Intake;
import org.firstinspires.ftc.teamcode.components.Shooter;

@Config
@TeleOp(group = "testing", name = "Interpolation test")
public class InterpolationTest extends OpMode {

    Shooter s;
    Intake intake;
    public static double p,i,d,f, targetVelocity;
    public double currentVelocity;
    public static double hoodPos, intakeSpd, transferSpd;

    public static boolean gateOpen = false;

    // hood pos 0.622

    @Override
    public void init() {
        s = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        targetVelocity = 0;
        intakeSpd = 0;
        transferSpd = 0;
    }

    @Override
    public void loop() {

        if(gateOpen) {
            s.setGatePos(0.685);
        }
        if(!gateOpen) {
            s.setGatePos(0.5);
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


        // 0 is .916
        // 90 is .714
        // 180 is .512
        // 270 is .31
        // 360 is .105
    }
}
