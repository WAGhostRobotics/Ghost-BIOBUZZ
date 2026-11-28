package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.autos.MainAuto.closeGate;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerDown;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerIntake;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerTime;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.gardenIntake;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.openGate;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.shootBalls;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.spinUp;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.stopFlowerIntake;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.transferOff;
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

@Autonomous(name = "2.5 Tip")
public class TwoAndHalfTip extends OpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startingPos = poseFactory.of(30.5, 8, 270);
    private final Pose shoot1 = poseFactory.of(52.78, 16.7865, 262);
    private final Pose halfwayGardenStart = poseFactory.of(52.78, 16.7865, 262);
    private final Pose halfwayGarden = poseFactory.of(26.08, 7.7222, 180);
    private final Pose toGarden = poseFactory.of(7.6436, 7.5857, 180);
    private final Pose shootOpposingStart = poseFactory.of(7.6436, 7.5857, 180);
    private final Pose shootOpposing = poseFactory.of(52.7049, 124.6598, 95);
    private final Pose shootOpposingControl1 = poseFactory.of(29.5132, 23.895, 0);
    private final Pose shootOpposingControl2 = poseFactory.of(10.5706, 84.8455, 0);
    private final Pose flowerAndShootStart = poseFactory.of(52.7049, 124.6598, 95);
    private final Pose flowerAndShoot = poseFactory.of(46.6729, 130.7417, 90);
    private final Pose flowerAndShootControl1 = poseFactory.of(43.4096, 107.2532, 0);
    private final Pose halfwayFlowerStart = poseFactory.of(46.6729, 130.7417, 90);
    private final Pose halfwayFlower = poseFactory.of(52.7822, 124.7003, 95);
    private final Pose halfwayFlowerControl1 = poseFactory.of(43.3059, 107.1871, 0);
    private final Pose justFlowerStart = poseFactory.of(52.7822, 124.7003, 90);
    private final Pose justFlower = poseFactory.of(25.65, 46.97, 180);
    private final Pose justFlowerControl1 = poseFactory.of(29.4072, 106.7981, 0);
    private final Pose shootHalf = poseFactory.of(13.24, 46.42, 180);
    private final Pose parkStart = poseFactory.of(10.3869, 47.0273, 180);
    private final Pose park = poseFactory.of(52.78, 124.7, 95);
    private final Pose parkControl1 = poseFactory.of(30.1471, 100.3063, 0);
    private final Pose point10Start = poseFactory.of(52.78, 124.7, 95);
    private final Pose point10 = poseFactory.of(13.53, 117.15, 90);

    public Path shoot1() {
        return Paths.line(startingPos, shoot1).linear(startingPos, shoot1);
    }

    public Path halfwayGarden() {
        return Paths.line(halfwayGardenStart, halfwayGarden).linear(halfwayGardenStart, halfwayGarden);
    }

    public Path toGarden() {
        return Paths.line(halfwayGarden, toGarden).constant(toGarden);
    }

    public Path shootOpposing() {
        return Paths.curve(shootOpposingStart, shootOpposingControl1, shootOpposingControl2, shootOpposing).linear(shootOpposingStart, shootOpposing);
    }

    public Path flowerAndShoot() {
        return Paths.curve(flowerAndShootStart, flowerAndShootControl1, flowerAndShoot).linear(flowerAndShootStart, flowerAndShoot);
    }

    public Path halfwayFlower() {
        return Paths.curve(halfwayFlowerStart, halfwayFlowerControl1, halfwayFlower).linear(halfwayFlowerStart, halfwayFlower);
    }

    public Path justFlower() {
        return Paths.curve(justFlowerStart, justFlowerControl1, justFlower).linear(justFlowerStart, justFlower);
    }

    public Path shootHalf() {
        return Paths.line(justFlower, shootHalf).constant(shootHalf);
    }

    public Path park() {
        return Paths.curve(parkStart, parkControl1, park).linear(parkStart, park);
    }

    public Path path10() {
        return Paths.line(point10Start, point10).linear(point10Start, point10);
    }

    public Command flowerAndIntake() {
        return parallel(
                flowerTime,
                follow(follower, flowerAndShoot())
        );
    }

    public Command flowerAndIntake2() {
        return parallel(
                flowerIntake(),
                follow(follower, shootHalf()),
                flowerTime
        );
    }

    public Command stopIntakeAndGoShoot() {
        return parallel(
                stopFlowerIntake(),
                follow(follower, park())
        );
    }

    public Command toGardenAndIntake() {
        return parallel(
                gardenIntake(),
                follow(follower, toGarden())
        );
    }

    public static Command ayushWait = waitMs(300);




    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                spinUp,
                follow(follower, shoot1()),
                openGate,
                shootBalls(),
                closeGate,
                transferOff,
                follow(follower, halfwayGarden()),
                toGardenAndIntake(),
                follow(follower, shootOpposing()),
                openGate,
                ayushWait,
                shootBalls(),
                flowerIntake(),
                flowerAndIntake(),
                follow(follower, halfwayFlower()),
                stopFlowerIntake(),
                openGate,
                shootBalls(),
                closeGate,
                follow(follower, justFlower()),
                flowerDown,
                flowerAndIntake2(),
                stopIntakeAndGoShoot(),
                follow(follower, park()),
                openGate,
                shootBalls(),
                follow(follower, path10())
        );
    }

    double targetVelocity = 1360;
    double P = 0.0055 , I=0.0006 , D=0, F=0.009;


    @Override
    public void init() {
        Scheduler.reset();

        Charlie.init(hardwareMap, false);
        follower.setPose(startingPos);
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
