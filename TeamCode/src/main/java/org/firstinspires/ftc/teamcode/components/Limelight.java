package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES;
import static org.firstinspires.ftc.teamcode.core.Charlie.follower;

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

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Limelight {

    Limelight3A limelight;

    public Limelight(HardwareMap h) {
        limelight = h.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(1);
        limelight.start();
    }

    public boolean hiveUp(String alliance) {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) return false;

        boolean red = alliance.toLowerCase().startsWith("r");

        for (LLResultTypes.FiducialResult f : result.getFiducialResults()) {
            int id = f.getFiducialId();
            if (red && id >= 30 && id <= 37) return true;   // both red hive cells
            if (!red && id >= 38 && id <= 45) return true;  // both blue hive cells
        }
        return false;
    }



    public void stop() {
        limelight.stop();
    }
    public void pipelineSwitch(int n) {
        limelight.pipelineSwitch(n);
    }
}
