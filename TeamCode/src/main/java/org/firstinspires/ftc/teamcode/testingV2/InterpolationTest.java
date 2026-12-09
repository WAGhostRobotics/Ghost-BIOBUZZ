package org.firstinspires.ftc.teamcode.testingV2;

import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A3;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B3;
import static org.firstinspires.ftc.teamcode.core.Tomago.follower;
import static org.firstinspires.ftc.teamcode.core.Tomago.intake;
import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Tomago;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config
@TeleOp(group = "testing", name = "Interpolation test")
public class InterpolationTest extends OpMode {
    public static double p,i,d,f, targetVelocity;
    public double currentVelocity;
    public static double hoodPos, intakeSpd, transferSpd;
    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    Pose targetHive;

    double distance;

    // hood pos 0.622

    @Override
    public void init() {
        targetVelocity = 0;
        hoodPos = 0.62;

        Tomago.init(hardwareMap);

        follower.setPose(cornerPose);
        follower.update();

    }

    @Override
    public void loop() {

        shooter.setHoodPos(hoodPos);

        if(gamepad1.right_trigger > 0.02) {
            intake.runTransfer(transferSpd);
        } else {
            intake.runTransfer(0);
        }

        if(gamepad1.left_trigger > 0.02) {
            intake.runIntake(intakeSpd);
        } else {
            intake.runIntake(0);
        }

        if(gamepad1.right_trigger > 0.05 && gamepad1.left_trigger > 0.05) {
            shooter.setOpenGate();
        } else {
            shooter.setCloseGate();
        }

        shooter.setPIDF(p,i,d,f);
        shooter.setTargetVelocity(targetVelocity);
        currentVelocity = shooter.getCurrentVelocity();
        shooter.flywheelUpdate();

        if (follower.pose().y() < 72.000) {
            if (follower.pose().x() < 46.75) targetHive = HIVE_A3;
            else if (follower.pose().x() <= 94.75) targetHive = HIVE_A2;
            else targetHive = HIVE_A1;
        } else {
            if (follower.pose().x() < 46.75) targetHive = HIVE_B3;
            else if (follower.pose().x() <= 94.75) targetHive = HIVE_B2;
            else targetHive = HIVE_B1;
        }


        double robotTargetHeading = Math.toDegrees(Math.atan2(targetHive.y() - follower.pose().y(),
                targetHive.x() - follower.pose().x()));   // degrees

        double targetAngle = robotTargetHeading - (Math.toDegrees(follower.pose().heading()));
        targetAngle = ((targetAngle % 360) + 360) % 360;

        double turret1Pos = (-0.00224444 * targetAngle) + 0.9044;

        shooter.setTurret1Pos(turret1Pos);
        shooter.setTurret2Pos(turret1Pos);
        shooter.setTurret3Pos(1 - turret1Pos);

        distance = Tomago.follower.pose().distance(targetHive);
        follower.update();


        telemetry.addData("target velocity:", targetVelocity);
        telemetry.addData("current velocity:", currentVelocity);
        telemetry.addData("error: ", shooter.getFlywheelError());
        telemetry.addData("power", shooter.getFlywheelPower());
        telemetry.addData("intake speed: ", intake.getIntakePower());
        telemetry.addData("transfer power: ", intake.getTransferPower());
        telemetry.addData("gate pos: ", shooter.getGatePos());
        telemetry.addData("hood pos: ", shooter.getHoodPos());
        telemetry.addData("distance: ", distance);

        telemetry.update();

    }
}
