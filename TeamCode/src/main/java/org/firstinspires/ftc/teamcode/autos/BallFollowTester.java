package org.firstinspires.ftc.teamcode.autos;

import static org.firstinspires.ftc.teamcode.core.Charlie.follower;
import static org.firstinspires.ftc.teamcode.core.Charlie.intake;
import static org.firstinspires.ftc.teamcode.core.Charlie.shooter;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.components.ballfollow.BallFollow;
import org.firstinspires.ftc.teamcode.core.Charlie;

@Autonomous
public class BallFollowTester extends OpMode {

    double intakeSpeed = 0.8;
    double transferSpeed = 0.6;
    double targetVelocity = 600;   // low so balls get tossed back onto the floor (1360 = normal shot)
    double hoodpos = 0.25;

    BallFollow ballFollow;

    @Override
    public void init() {
        Charlie.init(hardwareMap, false);   // blue flag only matters for Align, not ball follow
        ballFollow = new BallFollow(hardwareMap);

        intake.setPolliUp();
        shooter.setHoodPos(hoodpos);
    }

    @Override
    public void start() {
        intake.setIntakeSpeed(intakeSpeed);
        intake.setTransferSpeed(transferSpeed);
        shooter.openGates();
        shooter.setTargetVelocity(targetVelocity);
    }

    @Override
    public void loop() {
        ballFollow.update();       // sets the drive powers
        follower.update();         // applies them
        shooter.shooterUpdate();   // shooter velocity PID
    }
}
