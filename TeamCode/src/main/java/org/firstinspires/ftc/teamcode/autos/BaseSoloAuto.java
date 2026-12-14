package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.autos.MainAuto.FlowerWait;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.autoIntake;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerDown;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerSequence;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerUp;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.gardenWait;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.shootDelay;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.shootSequence;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.spinUpTime;
import static org.firstinspires.ftc.teamcode.core.Tomago.follower;
import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.core.Tomago;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;

import org.firstinspires.ftc.teamcode.components.Limelight;

@Config
public abstract class BaseSoloAuto extends OpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(31.3415, 8.3121, 270);
    private final Pose shoot1 = poseFactory.of(46.75, 16.75, 270);
    private final Pose garden = poseFactory.of(9.2796, 7.7919, -90.1444);
    private final Pose gardenControl1 = poseFactory.of(9.3286, 27.1993, 0);
    private final Pose shoot2 = poseFactory.of(46.75, 118.75, -117.114);
    private final Pose shoot2Control1 = poseFactory.of(9.2796, 32.0412, 0);
    private final Pose shoot2Control2 = poseFactory.of(30.8143, 87.6278, 0);
    private final Pose flower1 = poseFactory.of(46.7678, 127, 90);
    private final Pose shoot3 = poseFactory.of(46.75, 118.75, 89.896);
    private final Pose halfwayFlower = poseFactory.of(30.4732, 47.1298, -82.7063);
    private final Pose halfwayFlowerControl1 = poseFactory.of(24.6732, 92.4451, 0);
    private final Pose flower2 = poseFactory.of(15.1651, 46.8818, -179.0718);
    private final Pose halfwayShoot = poseFactory.of(30.5191, 47.1309, 180);
    private final Pose shoot4 = poseFactory.of(46.75, 118.75, -135);
    private final Pose shoot4Control1 = poseFactory.of(16.75, 88.75, 0);
    private final Pose park = poseFactory.of(13.75, 94.75, 90);

    //used for crossing the field without running into the hive structure
    private final Pose crossControl1 = poseFactory.of(16.75, 46.75, 0);
    private final Pose crossControl2 = poseFactory.of(16.75, 88.75, 0);

    public Path shoot1() {
        return Paths.line(start, shoot1).constant(shoot1);
    }

    public Path garden() {
        return Paths.curve(shoot1, gardenControl1, garden).tangent();
    }

    public Path shoot2() {
        return Paths.curve(garden, shoot2Control1, shoot2Control2, shoot2).reverseTangent();
    }

    public Path flower1() {
        return Paths.line(shoot2, flower1).constant(flower1);
    }

    public Path shoot3() {
        return Paths.line(flower1, shoot3).reverseTangent();
    }

    public Path halfwayFlower() {
        return Paths.curve(shoot3, halfwayFlowerControl1, halfwayFlower).tangent();
    }

    public Path flower2() {
        return Paths.line(halfwayFlower, flower2).tangent();
    }

    public Path halfwayShoot() {
        return Paths.line(flower2, halfwayShoot).constant(halfwayShoot);
    }

    public Path shoot4() {
        return Paths.curve(halfwayShoot, shoot4Control1, shoot4).reverseTangent();
    }

    public Path park() {
        return Paths.line(shoot4, park).constant(park);
    }

    public Path toPose(Pose target) {
        Pose current = follower.pose();
        boolean onSideA = current.y() < 72.0;
        boolean targetOnSideA = target.y() < 72.0;

        //already on same side so curving is optional
        if (onSideA == targetOnSideA) {
            return Paths.line(current, target).constant(target);
        }
        //curve out to avoid middle structure
        if (onSideA) {
            return Paths.curve(current, crossControl1, crossControl2, target).constant(target);
        }
        return Paths.curve(current, crossControl2, crossControl1, target).constant(target);
    }

    private Command driveTo(Pose target) {
        //already close enough (within 2.0 threshold) so don't move
        if (follower.pose().distance(target) < 2.0) return instant(() -> {});
        return sequential(
                follow(follower, toPose(target)),
                shootDelay
        );
    }

    private Command goToHive() {
        //lazy commands are constructed at runtime so you can make them dynamic
        return lazy(() -> {
            Pose hive = Limelight.getCurrentHive();
            return driveTo(new Pose(hive.x(), hive.y(), follower.pose().heading()));
        });
    }

    private Command returnTo(Pose spot) {
        //the next prebuilt path starts from here
        return lazy(() -> driveTo(spot));
    }

    private Command gardenIntake() {
        return parallel(
                follow(follower, garden()),
                autoIntake
        );
    }

    private Command flowerOne() {
        return parallel(
                follow(follower, flower1()),
                flowerSequence()
        );
    }

    private Command flowerTwo() {
        return parallel(
                follow(follower, flower2()),
                flowerDown,
                autoIntake
        );
    }

    public Command autoRoutine() {
        return sequential(
                spinUpTime,
                follow(follower, shoot1()),
                shootDelay,
                goToHive(),
                shootSequence(),
                returnTo(shoot1),
                gardenIntake(),
                gardenWait,
                follow(follower, shoot2()),
                shootDelay,
                goToHive(),
                shootSequence(),
                returnTo(shoot2),
                flowerOne(),
                follow(follower, shoot3()),
                shootDelay,
                flowerUp,
                goToHive(),
                shootSequence(),
                returnTo(shoot3),
                follow(follower, halfwayFlower()),
                flowerTwo(),
                FlowerWait,
                follow(follower, halfwayShoot()),
                follow(follower, shoot4()),
                shootDelay,
                goToHive(),
                shootSequence(),
                returnTo(shoot4),
                follow(follower, park())
        );
    }

    @Override
    public void init() {
        Scheduler.reset();

        Tomago.init(hardwareMap);
        follower.setPose(start);
        follower.update();



        shooter.setCloseGate();
        shooter.setHoodPos(0.574);
        Tomago.intake.setFlowerUp();

    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        shooter.setTargetVelocity(1710);
        shooter.flywheelUpdate();

        Tomago.shooter.setTargetHive(follower.pose().x(), follower.pose().y());
        Tomago.shooter.rotateTurret(follower.pose().x(), follower.pose().y(), follower.pose().heading());


        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }
}
