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

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.core.Tomago;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.teleop.Main;

@Config
@TeleOp(group = "testing", name = "Interpolation test")
public class InterpolationTest extends OpMode {
    public static double p,i,d,f, targetVelocity;
    public double currentVelocity;
    public static double hoodPos, intakeSpd, transferSpd, turretOff;
    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    Pose targetHive;

    public static boolean openGate = false;

    double distance;

    // hood pos 0.622

    @Override
    public void init() {
        targetVelocity = 0; //far is 1620-1640 rpm
        hoodPos = 0.376; //new zero

        p=0.00187;
        i=0;
        d=0;
        f=0.0004;

        intakeSpd = 0.8;
        transferSpd = 0.8;

        Tomago.init(hardwareMap);

        follower.setPose(cornerPose);
        follower.update();

        intake.setFlowerUp();
        shooter.setTurret1Pos(0.5);
        shooter.setTurret2Pos(0.5);
        shooter.setTurret3Pos(0.5);

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }



    @Override
    public void loop() {

        shooter.setHoodPos(hoodPos);
        if(gamepad1.right_trigger > 0.2) {
            intake.runTransfer(transferSpd);
        } else {
            intake.runTransfer(0);
        }

        if(gamepad1.left_trigger > 0.2) {
            intake.runIntake(intakeSpd);
        } else {
            intake.runIntake(0);
        }

        if(gamepad1.left_trigger > 0.2 && gamepad1.right_trigger > 0.2) {
            shooter.setOpenGate();
        } else {
            shooter.setCloseGate();
        }

        shooter.setPIDF(p,i,d,f);
        shooter.setTargetVelocity(targetVelocity);
        currentVelocity = shooter.getCurrentVelocity();
        shooter.flywheelUpdate();

        Tomago.shooter.setTargetHive(follower.pose().x(), follower.pose().y());
//      Tomago.shooter.setTargetHive(follower.pose().y());
        distance = follower.pose().distance(Tomago.shooter.getTargetHive());
        Tomago.shooter.rotateTurret(follower.pose().x(), follower.pose().y(), follower.pose().heading());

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
        telemetry.addData("turret 1 pos: ", shooter.getTurret1Pos());
        telemetry.addData("turret 3 pos: ", shooter.getTurret3Pos());
        telemetry.addData("robot x",follower.pose().x());
        telemetry.addData("robot y",follower.pose().y());
        telemetry.addData("target x",shooter.getTargetHive().x());
        telemetry.addData("target y",shooter.getTargetHive().y());
        telemetry.addData("V correction", shooter.V_correction);
        telemetry.update();
    }
}
