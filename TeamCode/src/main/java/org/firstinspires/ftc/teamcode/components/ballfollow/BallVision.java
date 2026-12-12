package org.firstinspires.ftc.teamcode.components.ballfollow;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Pipeline: LLResult -> getYellowBalls -> getClosest -> toFieldPose.
 * Only getYellowBalls reads the LLResult; each later step takes the previous step's output.
 */
public class BallVision {

    // Camera mount (inches / degrees). Measure these on the robot.
    static final double CAM_HEIGHT = 12.25;     // lens height off the floor
    static final double BALL_HEIGHT = 1.4;  // ball center height (radius)
    static final double CAM_PITCH = -22;     // negative = tilted down
    static final double CAM_X_OFFSET = 5.32;   // + = camera ahead of robot center
    static final double CAM_Y_OFFSET = 0;   // + = camera left of robot center

    static final double MAX_DIST = 120;     // ignore estimates farther than this (inches)

    /** One detected ball, robot oriented, straight from Limelight. */
    public static class Ball {
        public final double tx;       // degrees, + = ball to the right
        public final double ty;       // degrees, + = ball above crosshair
        public final double heading;  // radians, + = ball to the left (Pedro convention)
        public final double area;     // % of image, bigger = closer

        Ball(double tx, double ty, double area) {
            this.tx = tx;
            this.ty = ty;
            this.heading = Math.toRadians(-tx);
            this.area = area;
        }
    }

    /** 1. Every yellow ball in view, robot oriented. Empty list if none. */
    public List<Ball> getYellowBalls(LLResult result) {
        List<Ball> balls = new ArrayList<>();
        if (result == null || !result.isValid()) return balls;

        for (LLResultTypes.DetectorResult d : result.getDetectorResults()) {
            if (!d.getClassName().equalsIgnoreCase("yellow")) continue;
            balls.add(new Ball(d.getTargetXDegrees(), d.getTargetYDegrees(), d.getTargetArea()));
        }
        return balls;
    }

    /** 2. Closest ball in the list (biggest in the image). Null if the list is null or empty. */
    public Ball getClosest(List<Ball> balls) {
        if (balls == null) return null;
        Ball closest = null;
        for (Ball b : balls) {
            if (closest == null || b.area > closest.area) closest = b;
        }
        return closest;
    }

    /** 3. Any ball as a field-oriented Pedro pose, heading = facing the ball. Null if no ball or bad estimate. */
    public Pose toFieldPose(Ball ball, Pose robotPose) {
        if (ball == null || robotPose == null) return null;

        // Distance from the camera, on the floor
        double angle = Math.toRadians(CAM_PITCH + ball.ty);
        double forward = (BALL_HEIGHT - CAM_HEIGHT) / Math.tan(angle);
        if (Double.isNaN(forward) || forward <= 0 || forward > MAX_DIST) return null;

        double left = forward * Math.tan(Math.toRadians(-ball.tx));

        // Camera frame -> robot frame
        double robotX = forward + CAM_X_OFFSET;
        double robotY = left + CAM_Y_OFFSET;

        // Robot frame -> field frame
        double h = robotPose.heading();
        double fieldX = robotPose.x() + robotX * Math.cos(h) - robotY * Math.sin(h);
        double fieldY = robotPose.y() + robotX * Math.sin(h) + robotY * Math.cos(h);

        double headingToBall = Math.atan2(fieldY - robotPose.y(), fieldX - robotPose.x());

        return new Pose(fieldX, fieldY, headingToBall);
    }

    // Convenience one-liners. If you also need the Ball (e.g. for telemetry),
    // call the steps above yourself so everything comes from the same frame.

    /** Closest yellow ball straight from an LLResult. Null if none. */
    public Ball getClosestYellow(LLResult result) {
        return getClosest(getYellowBalls(result));
    }

    /** Closest yellow ball as a field pose straight from an LLResult. Null if none or bad estimate. */
    public Pose getClosestYellowField(LLResult result, Pose robotPose) {
        return toFieldPose(getClosestYellow(result), robotPose);
    }
}
