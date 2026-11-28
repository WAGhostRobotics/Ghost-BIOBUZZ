package org.firstinspires.ftc.teamcode.teleop;


import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static org.firstinspires.ftc.teamcode.core.Charlie.follower;
import static org.firstinspires.ftc.teamcode.core.Charlie.intake;
import static org.firstinspires.ftc.teamcode.core.Charlie.interpolation;
import static org.firstinspires.ftc.teamcode.core.Charlie.shooter;

import com.acmerobotics.dashboard.config.Config;
import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;
import com.arcrobotics.ftclib.gamepad.ToggleButtonReader;
import com.pedropathing.controllers.PIDController;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Charlie;

@TeleOp (name = "red teleop")
@Config
public class Main_Red extends OpMode {
    Command openGateAfterWait;
    boolean wasAligning = false;
    Pose cornerPose = new Pose(7.75, 8.21, Math.toRadians(90));
    public static double alignKp = 1.5;
    public static double alignKd = 0.1;
    public static double maxAlignTurn = 0.6;
    PIDController alignController = new PIDController(alignKp, 0, alignKd);
    double hoodpos = 0.25;
    public static double targetVelocity;
    double P = 0.0055 , I=0.0006 , D=0, F=0.009;
    ToggleButtonReader headingReset, polliButton;
    public double distance;

    boolean blue = false;
    Pose HIVE_A, HIVE_B, targetHive;
    double targetHeading, headingError;

    boolean aligning;
    Pose robotPose;
    boolean polliUp = true;

    @Override
    public void init() {

        Charlie.init(hardwareMap, false);

        shooter.closeGates();
        intake.setPolliUp();

        shooter.setHoodPos(hoodpos);

        headingReset = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.B);
        polliButton = new ToggleButtonReader(new GamepadEx(gamepad1), GamepadKeys.Button.RIGHT_BUMPER);

        follower.setPose(cornerPose);
        follower.update();

        Scheduler.reset();

    }

    @Override
    public void loop() {

        robotPose = follower.pose(); // returns a Pose object

        aligning = gamepad1.right_trigger > 0.02 && gamepad1.left_trigger > 0.02;

        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                follower.pose().heading()
        );

        if (aligning) {

            targetHeading = Math.atan2(targetHive.y() - robotPose.y(),
                                       targetHive.x() - robotPose.x()) + Math.PI;   // radians

            alignController.kP = alignKp;
            alignController.kD = alignKd;

            powers = ManualDrive.headingLock(
                    follower,
                    alignController,
                    powers,
                    targetHeading
            );

            double turn = Math.max(-maxAlignTurn, Math.min(maxAlignTurn, powers.turn()));
            powers = new DrivePowers(powers.forward(), powers.strafe(), turn);
        }

        follower.manual(powers);

        double err = targetHeading - robotPose.heading();
        headingError = Math.toDegrees(Math.atan2(Math.sin(err), Math.cos(err)));

        // relocalise button -- goes to some random position everytime but when done in init, it does what I want it to do
        if (headingReset.wasJustPressed()) {
            follower.setPose(cornerPose);
        }

        follower.update();

        headingReset.readValue();

        // DRIVETRAIN STUFF IS OVER

        if(gamepad1.left_trigger > 0.02) {
            intake.setIntakeSpeed(0.8);
        } else {
            intake.setIntakeSpeed(0.3);
        }

        if (gamepad1.right_trigger > 0.3) {
            intake.setTransferSpeed(0.9);
        } else {
            intake.setTransferSpeed(0);
        }

        if (aligning && !wasAligning) {
            openGateAfterWait = sequential(
                    waitUntil(() -> Math.abs(headingError) < 2
                            && Math.abs(targetVelocity - shooter.getCurrentVelocity()) < 20),
                    instant(() -> shooter.openGates())
            );
            schedule(openGateAfterWait);
        } else if (!aligning) {
            if (openGateAfterWait != null) {
                Scheduler.cancel(openGateAfterWait);
            }
            shooter.closeGates();
        }
        wasAligning = aligning;

        Scheduler.execute();

        if (polliButton.wasJustPressed()) {
            if (polliUp) {
                intake.setPolliDown();
                polliUp = false;
            } else {
                intake.setPolliUp();
                polliUp = true;
            }
        }

        polliButton.readValue();

        distance = robotPose.distance(targetHive);

        targetVelocity = interpolation.getVelocity(distance);

        shooter.setPIDF(P,I,D,F);
        shooter.setTargetVelocity(targetVelocity);
        shooter.shooterUpdate();

        telemetry.addData("current velocity: ", shooter.getCurrentVelocity());
        telemetry.addData("target velocity: ", targetVelocity);
        telemetry.addData("error: ", targetVelocity- shooter.getCurrentVelocity());
        telemetry.addData("power: ", shooter.power);
        telemetry.addData("hood pos: ", hoodpos);
        telemetry.addData("Robot X", robotPose.x());
        telemetry.addData("Robot Y", robotPose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
        telemetry.addData("target heading",
                Math.toDegrees(Math.atan2(Math.sin(targetHeading), Math.cos(targetHeading))));
        telemetry.addData("heading error: ", headingError);
        telemetry.addData("distance: ", distance);

        telemetry.update();
    }
}