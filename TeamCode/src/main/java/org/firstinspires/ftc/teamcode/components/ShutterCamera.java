package org.firstinspires.ftc.teamcode.components;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

/**
 * goBILDA global shutter USB camera (SKU 3122-0004-0001).
 * It only sends video, so the Control Hub finds the AprilTags using VisionPortal.
 * The camera must be named "Webcam 1" in the robot configuration.
 *
 * BIOBUZZ tags move with the hives, so don't use them to find the robot's field position.
 */
public class ShutterCamera {

    private final AprilTagProcessor tagProcessor;
    private final VisionPortal portal;

    public ShutterCamera(HardwareMap hardwareMap) {
        tagProcessor = new AprilTagProcessor.Builder()
                // goBILDA's calibration for 640x480 only; change it if the resolution changes
                .setLensIntrinsics(545.584, 545.584, 350.588, 223.150)
                .build();

        portal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .setCameraResolution(new Size(640, 480))
                // this camera only supports 640x480 in MJPEG
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(tagProcessor)
                .build();
    }

    // "Up" means we can see any tag from that alliance's hive cells
    public boolean hiveUp(String alliance) {
        boolean red = alliance.toLowerCase().startsWith("r");

        for (AprilTagDetection detection : getDetections()) {
            if (detection instanceof AprilTagClusterDetection) {
                // the SDK's cluster names start with the alliance, e.g. "BLUE SCORING"
                String name = ((AprilTagClusterDetection) detection).metadata.name;
                if (name.startsWith(red ? "RED" : "BLUE")) return true;
            } else if (detection instanceof AprilTagSingleDetection) {
                int id = ((AprilTagSingleDetection) detection).id;
                if (red && id >= 30 && id <= 37) return true;   // both red hive cells
                if (!red && id >= 38 && id <= 45) return true;  // both blue hive cells
            }
        }
        return false;
    }

    public List<AprilTagDetection> getDetections() {
        return tagProcessor.getDetections();
    }

    // STREAMING means the camera is working
    public VisionPortal.CameraState getState() {
        return portal.getCameraState();
    }

    public double getFps() {
        return portal.getFps();
    }

    public void stop() {
        portal.close();
    }
}
