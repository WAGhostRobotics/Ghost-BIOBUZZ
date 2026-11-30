package org.firstinspires.ftc.teamcode.testingV2;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Intake;

@Config
@TeleOp(group = "testing", name = "rev distance sensor test")
public class revDistTest extends OpMode {
    Intake i;
    public static double threshhold;

    @Override
    public void init() {
        i = new Intake(hardwareMap);
    }

    @Override
    public void loop() {

        telemetry.addData("distance ball 1: " ,i.getDistanceBall1());
        telemetry.addData("detecting first ball: ", i.detectFirstBall(threshhold));
        telemetry.update();
    }
}
