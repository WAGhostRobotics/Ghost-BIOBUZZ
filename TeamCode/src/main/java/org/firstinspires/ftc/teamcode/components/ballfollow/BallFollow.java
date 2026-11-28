package org.firstinspires.ftc.teamcode.components.ballfollow;

import static org.firstinspires.ftc.teamcode.core.Charlie.follower;

import com.acmerobotics.dashboard.config.Config;
import com.arcrobotics.ftclib.controller.PIDController;
import com.pedropathing.drivetrain.DrivePowers;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

@Config
public class BallFollow {

    public static double FWD_P = 0.08, FWD_I = 0, FWD_D = 0;
    public static double YAW_P = 1.0, YAW_I = 0, YAW_D = 0;
    public static double TARGET_AREA = 10;   // ball area right before it leaves the frame (measure it)
    public static double MIN_FORWARD = 0.25; // never slower than this
    public static double MAX_FORWARD = 0.7;
    public static double SEARCH_TURN = 0.3;  // spin speed when no ball is seen (+ = left)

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
}
