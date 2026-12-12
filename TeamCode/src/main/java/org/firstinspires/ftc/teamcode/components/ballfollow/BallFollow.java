package org.firstinspires.ftc.teamcode.components.ballfollow;

import static org.firstinspires.ftc.teamcode.core.Charlie.follower;

import com.acmerobotics.dashboard.config.Config;
import com.arcrobotics.ftclib.controller.PIDController;
import com.pedropathing.api.Paths;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.curves.Curve;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config
public class BallFollow {

    public static double FWD_P = 0.08, FWD_I = 0, FWD_D = 0;
    public static double YAW_P = 1.0, YAW_I = 0, YAW_D = 0;
    public static double TARGET_AREA = 10;   // ball area right before it leaves the frame (measure it)
    public static double MIN_FORWARD = 0.25; // never slower than this
    public static double MAX_FORWARD = 0.7;
    public static double SEARCH_TURN = 0.3;  // spin speed when no ball is seen (+ = left)
    public static double STEP_DIST = 12;     // genPath: how far along the base path one step goes (in)

    private final Limelight3A limelight;
    private final BallVision vision = new BallVision();
    private final PIDController forwardPID = new PIDController(FWD_P, FWD_I, FWD_D);
    private final PIDController yawPID = new PIDController(YAW_P, YAW_I, YAW_D);

    public BallFollow(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);   // your ball detector pipeline
        limelight.start();
    }

    /** Call every loop. Follows the closest ball; no ball = spin in place to look for one. */
    public void update() {
        BallVision.Ball ball = vision.getClosest(vision.getYellowBalls(limelight.getLatestResult()));

        double forward = 0;
        double turn = SEARCH_TURN;

        if (ball != null) {
            forwardPID.setPID(FWD_P, FWD_I, FWD_D);   // so dashboard tuning applies live
            yawPID.setPID(YAW_P, YAW_I, YAW_D);

            forward = Range.clip(forwardPID.calculate(0, TARGET_AREA - ball.area), MIN_FORWARD, MAX_FORWARD);
            turn = Range.clip(yawPID.calculate(0, ball.heading), -1, 1);
        }

        follower.manual(new DrivePowers(forward, 0, turn));
    }

    public void stop() {
        follower.manual(DrivePowers.zero());
    }

    private boolean chasingBall = false;

    /** True if a ball worth chasing is in view right now (same test genPath uses). */
    public boolean seesBall(double areaThreshold) {
        return findBallPose(areaThreshold) != null;
    }

    /** True if the last path genPath returned goes to a ball. */
    public boolean isChasingBall() {
        return chasingBall;
    }

    /** Field position of the closest ball above areaThreshold, or null if there isn't one. */
    private Pose findBallPose(double areaThreshold) {
        BallVision.Ball ball = vision.getClosest(vision.getYellowBalls(limelight.getLatestResult()));
        if (ball == null || ball.area <= areaThreshold) return null;
        return vision.toFieldPose(ball, follower.pose());
    }

    /**
     * Next path for a looping auto. Call it when the previous path hits follower.atParametricEnd().
     * Closest yellow ball bigger than areaThreshold -> line from here to the ball.
     * Otherwise (or once that ball is intaken and gone) -> the next STEP_DIST inches of basePath,
     * starting from the closest point on it, so its bends and heading changes are kept.
     * No braking between paths; only the last piece of basePath brakes.
     * Returns null once the robot is at the end of basePath, so the auto knows to stop.
     */
    public Path genPath(Path basePath, double areaThreshold) {
        Pose here = follower.pose();

        // Ball close enough -> straight to it
        Pose ballPose = findBallPose(areaThreshold);
        if (ballPose != null) {
            chasingBall = true;
            return Paths.line(here, ballPose).tangent()
                    .with(Constants.foresightConfig.brakeAtEnd.at(false));
        }
        chasingBall = false;

        // No ball -> next STEP_DIST inches of the base path, from the closest point on it
        Curve curve = basePath.curve;
        double t0 = curve.closestParameter(here.toVector2D());
        if (curve.remainingDistance(t0) < 2) return null;   // reached the end of the base path

        double done = curve.pathCompletion(t0);
        double t1 = curve.parameter(Math.min(1, done + STEP_DIST / curve.length()));

        Pose mid = basePath.get((t0 + t1) / 2);
        Pose next = basePath.get(t1);
        Path step = Paths.through(here, mid, next).linear(here, next);

        if (t1 >= 1) return step;   // last piece: brake and stop at the final point
        return step.with(Constants.foresightConfig.brakeAtEnd.at(false));
    }
}
