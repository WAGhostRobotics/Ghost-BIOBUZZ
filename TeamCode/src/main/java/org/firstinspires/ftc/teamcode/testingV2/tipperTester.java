package org.firstinspires.ftc.teamcode.testingV2;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.components.Limelight;
import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp(name = "Tipper Tester")
public class tipperTester extends OpMode {

    Limelight limelight;


    @Override
    public void init() {
        // hardwareMap is null until the SDK calls init(), so create hardware here
        limelight = new Limelight(hardwareMap);
    }

    // runs over and over after INIT, before PLAY, so you can test without starting
    @Override
    public void init_loop() {
        showHive();
    }

    @Override
    public void loop() {
        showHive();
    }

    private void showHive() {
        limelight.keepPipeline();
        telemetry.addData("Hive", limelight.hiveUp("blue") ? "UP" : "DOWN");

        // debug info: shows what the Limelight is actually sending us
        LLResult result = limelight.getLatestResult();
        telemetry.addData("Connected", limelight.isConnected());
        if (result == null) {
            telemetry.addLine("No result from Limelight yet");
        } else {
            telemetry.addData("Pipeline", "%d (%s)", result.getPipelineIndex(), result.getPipelineType());
            telemetry.addData("Valid", result.isValid());
            telemetry.addData("Staleness (ms)", result.getStaleness());

            StringBuilder ids = new StringBuilder();
            for (LLResultTypes.FiducialResult f : result.getFiducialResults()) {
                ids.append(f.getFiducialId()).append(' ');
            }
            telemetry.addData("Tag IDs seen", ids.length() == 0 ? "none" : ids.toString().trim());
        }
        // keeps counting up, so you can tell the screen is updating
        telemetry.addData("Runtime (s)", "%.1f", getRuntime());
        telemetry.update();
    }

    @Override
    public void stop() {
        if (limelight != null) limelight.stop();
    }
}
