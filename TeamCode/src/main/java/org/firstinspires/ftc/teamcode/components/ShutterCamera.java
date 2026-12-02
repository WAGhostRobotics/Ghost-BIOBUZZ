package org.firstinspires.ftc.teamcode.components;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.core.Tomago;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc;
import org.openftc.apriltag.AprilTagPose;

import java.util.HashMap;
import java.util.Objects;

public class ShutterCamera {
    /*
    create an object for the shutter camera, and make it recognize the
    positions of all four April tag in 3D space. With the position of
    the April tags, you can now return the position of the robot based
    on the angle at which the April tag is seen. after the x and Y of
    the robot is found, store those values and give it to the follower
    so that we don't rely on April tags the whole time but only when
    relocalization is necessary (have to localize least once during
    the match). assign the points of the four April tag IDs to some x
    interval of the robot and based on what x interval the robot is in,
    the robot is going to aim at the point of that certain April tag id
    and that is how we are going to align the turret.

    after relocalizing and knowing position of the robot, find the
    angle at which the turret should point to with atan2 (look at
    charlie code for reference). assign the target hive based on
    the x interval of the robot. do that in this class.

    there is a 3D map for the April tags based on their unique id
    in limelight, but I have not explored shutter so some things
    might be different.

    all methods, no real assignments
     */
    Limelight3A limelight;
    GoBildaPinpointDriver odo;

    final HashMap<Integer, Pose3D> AprilTagFieldPos = new HashMap<>(); //fill with all known positions
    final double[] offsets = new double[]{0.0, 0.0, 0.0}; // fill with the offsets from robot center but the last value is the yaw of the camera
    final double mountingAngle = 0.0; //replace with mouting angle
    public ShutterCamera(HardwareMap hardwareMap, GoBildaPinpointDriver odo) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();
        this.odo = odo;

    }
    public double[] getPoseFromLimelight() {
        Position robotPos = Tomago.position;
        Orientation robotOrientation = Tomago.orientation;
        LLResult limelightResult = limelight.getLatestResult();

        double x = 0;
        double y = 0;

        if (limelightResult.isValid()) {
            for (LLResultTypes.FiducialResult aprilTag : limelightResult.getFiducialResults()) {
                int id = aprilTag.getFiducialId();
                double tagDegX = aprilTag.getTargetXDegrees();
                double tagDegY = aprilTag.getTargetYDegrees();
                Position tagPos = Objects.requireNonNull(AprilTagFieldPos.get(id)).getPosition();

                double distance = Math.sqrt(Math.pow(tagPos.x - robotPos.x, 2) + Math.pow(tagPos.y - robotPos.y, 2) + Math.pow(tagPos.z - robotPos.z, 2));
                x = tagPos.x - (distance * Math.cos(tagDegX + robotOrientation.firstAngle));
                y = tagPos.y - (distance * Math.sin(tagDegY + robotOrientation.secondAngle));


            }

        } else {
            x = robotPos.x;
            y = robotPos.y;
        }
        Tomago.position.x = x;
        Tomago.position.y = y; // classes such as position also have to be replaced with an alternative

        return new double[]{x, y};


    }
}
