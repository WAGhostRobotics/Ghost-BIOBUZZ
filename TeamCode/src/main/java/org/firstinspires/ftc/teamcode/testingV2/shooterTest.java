package org.firstinspires.ftc.teamcode.testingV2;

import static org.firstinspires.ftc.teamcode.core.Tomago.intake;
import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Tomago;

@Config
@TeleOp(group = "testing", name = "Shooter test")
public class shooterTest extends OpMode {
    public static double p,i,d,f, targetVelocity;
    public double currentVelocity;
    public static double hoodPos, intakeSpd, transferSpd, turretOff;
    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(70));
    Pose targetHive;

    public static boolean openGate = false;

    double distance;

    // hood pos 0.622

    @Override
    public void init() {
        targetVelocity = 2000;
        hoodPos = 0.235;
//        p = 0.004;
//        i = 0.0001;
//        f = 0.065;
        p=0.0025;
        i=0;
        d=0;
        f=0.00044;
        intakeSpd = 0.8;
        transferSpd = 0.8;

        Tomago.init(hardwareMap);

//        follower.setPose(cornerPose);
//        follower.update();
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

//        Tomago.shooter.setTargetHive(follower.pose().x(), follower.pose().y());
//        distance = follower.pose().distance(Tomago.shooter.getTargetHive());
//        Tomago.shooter.rotateTurret(follower.pose().x(), follower.pose().y(), follower.pose().heading());

//        follower.update();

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
        telemetry.update();
    }
}
