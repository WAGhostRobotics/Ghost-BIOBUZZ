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
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.core.Tomago;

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

    public enum TargetState {
        A_UP_IN_RANGE, B_UP_IN_RANGE,
        A_UP_OUT_OF_RANGE, B_UP_OUT_OF_RANGE,
        NONE
    }

    public enum Flowers { FLOWER_1, FLOWER_2 }

    public static double MAX_SHOOTING_DISTANCE = 70.0;
    public static double MAX_LATERAL_OFFSET = 20.0;

    private boolean contains(int[] array, int target) {
        for (int id : array) if (id == target) return true;
        return false;
    }

    public TargetState getTargetState(int[] tagsA, int[] tagsB) {
        LLResult result = Tomago.limelight.getLatestResult();
        if (result == null || !result.isValid()) return TargetState.NONE;

        double sumXa = 0, sumYa = 0, sumZa = 0;
        int countA = 0;

        double sumXb = 0, sumYb = 0, sumZb = 0;
        int countB = 0;

        for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
            int id = tag.getFiducialId();
            Pose3D camPose = tag.getTargetPoseCameraSpace();

            double xInches = camPose.getPosition().x * 39.3701;
            double yInches = camPose.getPosition().y * 39.3701;
            double zInches = camPose.getPosition().z * 39.3701;

            if (contains(tagsA, id)) {
                sumXa += xInches; sumYa += yInches; sumZa += zInches;
                countA++;
            } else if (contains(tagsB, id)) {
                sumXb += xInches; sumYb += yInches; sumZb += zInches;
                countB++;
            }
        }

        if (countA == 0 && countB == 0) return TargetState.NONE;

        //compare heights to definitively know which side is UP
        boolean isA_Up;
        if (countA > 0 && countB > 0) {
            double avgYa = sumYa / countA;
            double avgYb = sumYb / countB;
            isA_Up = avgYa < avgYb;
        } else {
            isA_Up = (countA > 0);
        }

        //check range constraints against the side that is confirmed UP
        if (isA_Up) {
            double avgXa = sumXa / countA;
            double avgZa = sumZa / countA;
            boolean inRange = Math.abs(avgXa) <= MAX_LATERAL_OFFSET && avgZa <= MAX_SHOOTING_DISTANCE;
            return inRange ? TargetState.A_UP_IN_RANGE : TargetState.A_UP_OUT_OF_RANGE;
        } else {
            double avgXb = sumXb / countB;
            double avgZb = sumZb / countB;
            boolean inRange = Math.abs(avgXb) <= MAX_LATERAL_OFFSET && avgZb <= MAX_SHOOTING_DISTANCE;
            return inRange ? TargetState.B_UP_IN_RANGE : TargetState.B_UP_OUT_OF_RANGE;
        }
    }

    public static Pose getCurrentHive() {
        TargetState state;

        if (Tomago.team == Tomago.Team.RED) {
            state = Tomago.limelight.getTargetState(new int[]{34, 35, 36, 37}, new int[]{30, 31, 32, 33});
        } else {
            state = Tomago.limelight.getTargetState(new int[]{38, 39, 40, 41}, new int[]{42, 43, 44, 45});
        }

        //determine which half of the field the robot is currently on
        boolean onSideA = Tomago.follower.pose().y() < 72.0;

        //if we are on that side with the direction up
        boolean validTarget = false;
        if (onSideA && state == TargetState.A_UP_IN_RANGE) {
            validTarget = true;
        } else if (!onSideA && state == TargetState.B_UP_IN_RANGE) {
            validTarget = true;
        }

        if (validTarget) return Tomago.follower.pose();
        else if (state == TargetState.A_UP_IN_RANGE || state == TargetState.A_UP_OUT_OF_RANGE) return GoalCoordinates.SHOOT_HIVE_A;
        else if (state == TargetState.B_UP_IN_RANGE || state == TargetState.B_UP_OUT_OF_RANGE) return GoalCoordinates.SHOOT_HIVE_B;
        else return Tomago.follower.pose();
    }
}
