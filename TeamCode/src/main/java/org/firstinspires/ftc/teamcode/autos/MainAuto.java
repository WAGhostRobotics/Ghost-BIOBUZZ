package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.core.Charlie;

public class MainAuto {

    public static Command spinUp = waitMs(1000);
    public static Command openGate = instant(() -> Charlie.shooter.openGates());
    public static Command intakeOn = instant(() -> Charlie.intake.setIntakeSpeed(0.8));
    public static Command transferOn = instant(() -> Charlie.intake.setTransferSpeed(0.8));
    public static Command shootTime = waitMs(2000);
    public static Command closeGate = instant(() -> Charlie.shooter.closeGates());
    public static Command intakeOff = instant(() -> Charlie.intake.setIntakeSpeed(0.3));
    public static Command transferOff = instant(() -> Charlie.intake.setTransferSpeed(0));
    public static Command gardenWait = waitMs(2000);
    public static Command flowerDown = instant(() -> Charlie.intake.setPolliDown());
    public static Command flowerTime = waitMs(3000);
    public static Command flowerUp = instant(() -> Charlie.intake.setPolliUp());

    public static Command shootBalls() {
        return parallel(
                transferOn,
                intakeOn,
                shootTime
        );
    }

    public static Command gardenIntake() {
        return parallel(
                intakeOn,
                transferOff,
                gardenWait
        );
    }

    public static Command flowerIntake() {
        return parallel(
                intakeOn,
                transferOff,
                closeGate,
                flowerDown
        );
    }

    public static Command stopFlowerIntake() {
        return parallel (
                intakeOff,
                flowerUp
        );
    }

}
