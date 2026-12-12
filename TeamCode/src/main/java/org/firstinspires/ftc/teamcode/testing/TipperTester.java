package org.firstinspires.ftc.teamcode.testing;

import static org.firstinspires.ftc.teamcode.core.Charlie.limelight;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Limelight;

@TeleOp(name = "Tipper Tester")
public class TipperTester extends OpMode {


    @Override
    public void init() {
        limelight = new Limelight(hardwareMap);
    }

    @Override
    public void loop() {
        telemetry.addData("Hive", limelight.hiveUp("red") ? "UP" : "DOWN");
        telemetry.update();
    }

    @Override
    public void stop() {
        limelight.stop();
    }
}