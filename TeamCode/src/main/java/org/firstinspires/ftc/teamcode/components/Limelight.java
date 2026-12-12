package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES;
import static org.firstinspires.ftc.teamcode.core.Tomago.follower;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Limelight {

    public static final int HIVE_PIPELINE = 1;

    Limelight3A limelight;
    private final ElapsedTime switchTimer = new ElapsedTime();

    public Limelight(HardwareMap h) {
        limelight = h.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(HIVE_PIPELINE);
        limelight.start();
    }

    // The camera boots on pipeline 0, and the switch request in the constructor can
    // fail while it's still starting up. Call this every loop: it re-sends the switch
    // (at most twice a second, since each one is a slow web request) until the camera
    // reports it's on HIVE_PIPELINE.
    public void keepPipeline() {
        // no point sending requests to a camera that isn't answering; they just stall the loop
        if (!limelight.isConnected()) return;
        LLResult result = limelight.getLatestResult();
        if (result != null && result.getPipelineIndex() == HIVE_PIPELINE) return;
        if (switchTimer.milliseconds() < 500) return;
        limelight.pipelineSwitch(HIVE_PIPELINE);
        switchTimer.reset();
    }

    public boolean hiveUp(String alliance) {
        LLResult result = limelight.getLatestResult();
        // Don't check result.isValid() here: it only means the Limelight picked a
        // "primary target" (tx/ty/ta), and it can be false even while tags are detected.
        // The fiducial list is filled on its own and is empty when no tags are seen.
        if (result == null) return false;

        boolean red = alliance.toLowerCase().startsWith("r");

        for (LLResultTypes.FiducialResult f : result.getFiducialResults()) {
            int id = f.getFiducialId();
            if (red && id >= 30 && id <= 37) return true;   // both red hive cells
            if (!red && id >= 38 && id <= 45) return true;  // both blue hive cells
        }
        return false;
    }



    public LLResult getLatestResult() {
        return limelight.getLatestResult();
    }

    public boolean isConnected() {
        return limelight.isConnected();
    }

    public void stop() {
        limelight.stop();
    }
    public void pipelineSwitch(int n) {
        limelight.pipelineSwitch(n);
    }
}
