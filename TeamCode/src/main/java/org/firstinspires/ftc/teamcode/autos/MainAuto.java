package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.core.Tomago;

public class MainAuto {
    public static Command startIntake = instant(() -> Tomago.intake.runIntake(0.8));
    public static Command stopIntake = instant(() -> Tomago.intake.runIntake(0));
    public static Command startTransfer = instant(() -> Tomago.intake.runIntake(0.8));
    public static Command stopTransfer = instant(() -> Tomago.intake.runIntake(0));
    public static Command openGate = instant(() -> Tomago.shooter.setOpenGate());
    public static Command closeGate = instant(() -> Tomago.shooter.setCloseGate());
    public static Command flowerUp = instant(() -> Tomago.intake.setFlowerUp());
    public static Command flowerDown = instant(() -> Tomago.intake.setFlowerDown());
    public static Command spinUp = waitMs(2000);
    public static Command shootTime = waitMs(2000);
    public static Command gardenFlowerWait = waitMs(1500);

    public static Command shootBalls() {
        return sequential(
                startIntake,
                startTransfer,
                openGate,
                shootTime,
                closeGate
        );
    }






}
