package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerSequence;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.flowerUp;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.shootDelay;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.shootSequence;
import static org.firstinspires.ftc.teamcode.autos.MainAuto.spinUpTime;
import static org.firstinspires.ftc.teamcode.core.Tomago.follower;
import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.core.OpModeStorage;
import org.firstinspires.ftc.teamcode.core.Tomago;

@Autonomous
public class WaringAuto extends OpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(31.3515, 132.8651, 90);
    private final Pose shoot1 = poseFactory.of(46.75, 118.75, 90);
    private final Pose flower = poseFactory.of(46.7678, 128, 88.4947);
    private final Pose shoot2 = poseFactory.of(46.75, 118.75, 88.4947);
    private final Pose park = poseFactory.of(12.75, 118.75, 180);

    public Path shoot1() {
        return Paths.line(start, shoot1).constant(shoot1);
    }

    public Path flower() {
        return Paths.line(shoot1, flower).tangent();
    }

    public Path shoot2() {
        return Paths.line(flower, shoot2).reverseTangent();
    }

    public Path park() {
        return Paths.line(shoot2, park).tangent();
    }

    private Command flowerCom() {
        return parallel(
                follow(follower, flower()),
                flowerSequence()
        );
    }

    public Command autoRoutine() {
        return sequential(
                spinUpTime,
                follow(follower, shoot1()),
                shootDelay,
                shootSequence(),
                flowerCom(),
                follow(follower, shoot2()),
                shootDelay,
                shootSequence(),
                flowerUp,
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

        shooter.setTargetVelocity(1720);
        shooter.flywheelUpdate();


        Tomago.shooter.setTargetHive(follower.pose().x(), follower.pose().y());
        Tomago.shooter.rotateTurret(follower.pose().x(), follower.pose().y(), follower.pose().heading());
    }
}
