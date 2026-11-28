package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.core.Charlie.follower;
import static org.firstinspires.ftc.teamcode.core.Charlie.intake;
import static org.firstinspires.ftc.teamcode.core.Charlie.shooter;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.core.Charlie;

@Autonomous(name = "Leave+Park Down")
public class LeaveAndParkDown extends OpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(7.7235, 78.75, 90);
    private final Pose path1 = poseFactory.of(9.5963, 92.3919, 90);
    private final Pose path1Control1 = poseFactory.of(13.4743, 91.8052, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }

// Autonomous routine
public Command autoRoutine() {
    return sequential(
            follow(follower, path1())
    );
}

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

    telemetry.addData("X", follower.pose().x());
    telemetry.addData("Y", follower.pose().y());
    telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
    telemetry.addData("Follower Mode", follower.mode());
    telemetry.update();

}
}
