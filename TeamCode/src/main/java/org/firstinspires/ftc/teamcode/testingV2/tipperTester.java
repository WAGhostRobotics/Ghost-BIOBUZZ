package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.ShutterCamera;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

@TeleOp(name = "Tipper Tester")
public class tipperTester extends OpMode {

    ShutterCamera camera;

    @Override
    public void init() {
        // hardwareMap is null until the SDK calls init(), so create hardware here
        camera = new ShutterCamera(hardwareMap);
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
        telemetry.addData("Hive", camera.hiveUp("blue") ? "UP" : "DOWN");

        // debug info: shows what the camera is actually seeing
        telemetry.addData("Camera", camera.getState());
        telemetry.addData("FPS", "%.0f", camera.getFps());

        StringBuilder seen = new StringBuilder();
        for (AprilTagDetection detection : camera.getDetections()) {
            if (seen.length() > 0) seen.append(", ");
            if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                seen.append(cluster.metadata.name)
                        .append(" (").append(cluster.percentClusterFound).append("% of tags)");
            } else if (detection instanceof AprilTagSingleDetection) {
                seen.append("ID ").append(((AprilTagSingleDetection) detection).id);
            }
        }
        telemetry.addData("Tags seen", seen.length() == 0 ? "none" : seen.toString());

        // keeps counting up, so you can tell the screen is updating
        telemetry.addData("Runtime (s)", "%.1f", getRuntime());
        telemetry.update();
    }

    @Override
    public void stop() {
        if (camera != null) camera.stop();
    }
}
