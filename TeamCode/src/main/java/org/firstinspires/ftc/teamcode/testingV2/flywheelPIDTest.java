package org.firstinspires.ftc.teamcode.testingV2;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Shooter;

@Config
@TeleOp(group = "testing", name = "flywheel PID Test")
public class flywheelPIDTest extends OpMode {

    Shooter s;
    public static double p,i,d,f, targetVelocity;
    public double currentVelocity;

    @Override
    public void init() {
        s = new Shooter(hardwareMap);
        targetVelocity = 0;
    }

    @Override
    public void loop() {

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
        telemetry.update();
    }
}
