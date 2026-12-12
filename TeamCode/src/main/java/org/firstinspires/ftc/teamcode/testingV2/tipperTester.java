package org.firstinspires.ftc.teamcode.testingV2;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.components.Limelight;
import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp(name = "Tipper Tester")
public class tipperTester extends OpMode {

    Limelight limelight;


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
        if (limelight != null) limelight.stop();
    }
}
