package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.core.Tomago;

public class MainAuto {
    public static Command startIntake = instant(() -> Tomago.intake.runIntake(0.65));
    public static Command stopIntake = instant(() -> Tomago.intake.runIntake(0));
    public static Command startTransfer = instant(() -> Tomago.intake.runTransfer(0.4));
    public static Command stopTransfer = instant(() -> Tomago.intake.runTransfer(0));
    public static Command autoIntake = instant(() -> Tomago.intake.autoIntake());
    public static Command flowerUp = instant(() -> Tomago.intake.setFlowerUp());
    public static Command flowerDown = instant(() -> Tomago.intake.setFlowerDown());


    public static Command openGate = instant(() -> Tomago.shooter.setOpenGate());
    public static Command closeGate = instant(() -> Tomago.shooter.setCloseGate());
    public static Command spinUpTime = waitMs(3000);
    public static Command shootTime = waitMs(1000);
    public static Command FlowerWait = waitMs(1700);
    public static Command gardenWait = waitMs(1000);
    public static Command shootDelay = waitMs(600);



    public static Command shootBalls() {
        return parallel(
                startIntake,
                startTransfer,
                shootTime
        );
    }

    public static Command shootBallsEndSeq() {
        return parallel(
                closeGate,
                stopTransfer,
                stopIntake
        );
    }


    public static Command shootSequence() {
        return sequential(
                openGate,
                shootBalls(),
                shootBallsEndSeq(),
                autoIntake
        );
    }

    public static Command flowerSequence() {
        return sequential(
                flowerDown,
                FlowerWait
        );
    }


}
