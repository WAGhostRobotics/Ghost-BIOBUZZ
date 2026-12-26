package org.firstinspires.ftc.teamcode.testingV2;

import static org.firstinspires.ftc.teamcode.core.Tomago.follower;
import static org.firstinspires.ftc.teamcode.core.Tomago.intake;
import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.core.Tomago;

/**
 * Tunes the fusion (bang-bang + feedforward) flywheel controller.
 *
 * SETUP: put the robot on blocks, keep hands clear, and open FTC Dashboard
 * (http://192.168.43.1:8080/dash). Tune under "Shooter" and "FusionTest".
 *
 * CONTROLS (same as Interpolation test)
 *   Left trigger            run intake
 *   Right trigger           run transfer
 *   Both triggers           open gate (shoot)
 *
 * STEPS
 *   1. kV: set measurePower to 0.6. When velocity is steady, copy "suggested kV"
 *      into Shooter.kV. Set measurePower back to 0.
 *   2. Set targetVelocity (about 1750). If error stays positive (too slow), raise kV.
 *      If it stays negative (too fast), lower kV. If it oscillates, lower kPHold.
 *   3. Shoot with both triggers. "lowest velocity" shows the drop. Release to reset
 *      on the next shot.
 *   4. Copy the final values into Shooter.java. Dashboard changes are not saved.
 */
@Config
@TeleOp(group = "testing", name = "Fusion test")
public class FusionTest extends OpMode {
    public static double targetVelocity, measurePower;
    public static double hoodPos = 0.574, intakeSpd = 0.8, transferSpd = 0.6;
    public static double kS = 0.05, kV = 0.00034, kPHold = 0.002;
    public static double bangBangRange = 80, overshootScale = 0.5;

    private final Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    private double lowest;
    private boolean shooting;

    @Override
    public void init() {
        targetVelocity = 0;
        measurePower = 0;

        Tomago.init(hardwareMap);

        follower.setPose(cornerPose);
        follower.update();
        intake.setFlowerUp();
    }

    @Override
    public void loop() {
        shooter.setHoodPos(hoodPos);

        shooter.setFusionGains(kS, kV, kPHold, bangBangRange, overshootScale);
        shooter.setTargetVelocity(targetVelocity);

        boolean intaking = gamepad1.left_trigger > 0.02;
        boolean transferring = gamepad1.right_trigger > 0.02;
        intake.runIntake(intaking ? intakeSpd : 0);
        intake.runTransfer(transferring ? transferSpd : 0);

        shooter.setTargetVelocity(targetVelocity);
        if (measurePower > 0) {
            shooter.setFlywheelSpeed(measurePower);
        } else if (targetVelocity > 0) {
            shooter.flywheelFusionUpdate();
        } else {
            shooter.setFlywheelSpeed(0);
        }
        double velocity = shooter.getCurrentVelocity();

        if (intaking && transferring) {
            if (!shooting) lowest = velocity;
            lowest = Math.min(lowest, velocity);
            shooter.setOpenGate();
        } else {
            shooter.setCloseGate();
        }
        shooting = intaking && transferring;

        shooter.setTargetHive(follower.pose().x(), follower.pose().y());
        shooter.rotateTurret(follower.pose().x(), follower.pose().y(), follower.pose().heading());
        follower.update();

        telemetry.addData("target velocity", targetVelocity);
        telemetry.addData("current velocity", velocity);
        telemetry.addData("error", targetVelocity - velocity);
        telemetry.addData("power", shooter.getFlywheelPower());
        telemetry.addData("lowest velocity", lowest);
        if (measurePower > 0 && velocity > 100) {
            telemetry.addData("suggested kV", "%.6f", (measurePower - kS) / velocity);
        }
        telemetry.addData("suggested kV", "%.6f", (measurePower - kS) / velocity);
        telemetry.addData("distance", follower.pose().distance(shooter.getTargetHive()));
        telemetry.update();
    }
}