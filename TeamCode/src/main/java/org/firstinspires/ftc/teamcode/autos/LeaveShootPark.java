package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.autos.MainAuto.closeGate;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.openGate;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.shootBalls;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.spinUp;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.transferOff;
import static org.firstinspires.ftc.teamcode.core.Charlie.follower;
import static org.firstinspires.ftc.teamcode.core.Charlie.intake;
import static org.firstinspires.ftc.teamcode.core.Charlie.shooter;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.core.Charlie;

@Autonomous (name = "Leave Shoot Park")
public class LeaveShootPark extends OpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(62.8669, 133.3732, 90);
    private final Pose path1 = poseFactory.of(57.6647, 120.3798, 90);
    private final Pose point2 = poseFactory.of(12.7974, 120.171, 90);

    public Path path1() {
        return Paths.line(start, path1).constant(path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).constant(point2);
    }

    private Command autoRoutine() {
        return sequential(
                spinUp,
                follow(follower, path1()),
                openGate,
                shootBalls(),
                closeGate,
                transferOff,
                follow(follower, path2())
        );
    }

    double targetVelocity = 1360;
    double P = 0.0055 , I=0.0006 , D=0, F=0.009;


    @Override
    public void init() {
        Scheduler.reset();

        Charlie.init(hardwareMap, false);
        follower.setPose(start);
        follower.update();

        shooter.closeGates();
        intake.setPolliUp();
    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {

        follower.update();
        Scheduler.execute();

        shooter.setPIDF(P,I,D,F);
        shooter.setTargetVelocity(targetVelocity);
        shooter.shooterUpdate();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();

    }
}
