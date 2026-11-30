//package org.firstinspires.ftc.teamcode.testingV1;
//
//import static org.firstinspires.ftc.teamcode.core.Tomago.intake;
//import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;
//
//import com.acmerobotics.dashboard.config.Config;
//import com.pedropathing.follower.Follower;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//
//@Config
//@TeleOp
//public class ShooterTest extends OpMode {
//    Follower follower;
//    public static double P, I, D, F;
//    public static double hoodPos = 0.20;
//    public static double targetVel = 0;
//
//    public static double transferSpeed;
//    public static double intakeSpeed;
//
//
//    @Override
//    public void init() {
//
//        Tomago.init(hardwareMap, false);
//        shooter.closeGates();
//    }
//
//    @Override
//    public void loop() {
//
//        if(gamepad1.left_trigger_pressed){
//            intake.setTransferSpeed(transferSpeed);
//            shooter.openGates();
//        }
//        else {
//            intake.setTransferSpeed(0);
//            shooter.closeGates();
//        }
//
//
//        intake.setIntakeSpeed(intakeSpeed);
//
//        shooter.setHoodPos(hoodPos);
//
//        shooter.setPIDF(P,I,D,F);
//        shooter.setTargetVelocity(targetVel);
//        shooter.shooterUpdate();
//
//        telemetry.addData("current velocity: ", shooter.getCurrentVelocity());
//        telemetry.addData("target velocity: ", targetVel);
//        telemetry.addData("error: ", targetVel- shooter.getCurrentVelocity());
//        telemetry.addData("power: ", shooter.power);
//        telemetry.addData("hood pos: ", hoodPos);
//        telemetry.update();
//    }
//}
