package org.firstinspires.ftc.teamcode.testingV1;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
public class UndershooterTest extends OpMode {
    public static double P, I, D, F;
    public static double targetVel = 0, intakeSpeed, transferSpeed;

    Undershooter us;


    @Override
    public void init() {
        us = new Undershooter(hardwareMap);
    }

    @Override
    public void loop() {

        us.setTransferSpeed(transferSpeed);
        us.setIntakeSpeed(intakeSpeed);

        us.setPID(P,I,D,F);
        us.setTargetVel(targetVel);
        us.update();

        telemetry.addData("current velocity: ", us.getCurrentVelocity());
        telemetry.addData("target velocity: ", targetVel);
        telemetry.addData("error: ", targetVel- us.getCurrentVelocity());
        telemetry.addData("power: ", us.power);
        telemetry.addData("P: ", P);
        telemetry.addData("I: ", I);
        telemetry.addData("D: ", D);
        telemetry.addData("F: ", F);
        telemetry.update();
    }
}
