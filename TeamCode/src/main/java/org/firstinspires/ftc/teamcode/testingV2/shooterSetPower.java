package org.firstinspires.ftc.teamcode.testingV2;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp
@Config
public class shooterSetPower extends OpMode {


    public static double shooterSpeed, intakeSpeed, hoodpos, transferSpeed;
    @Override
    public void init() {
        Tomago.init(hardwareMap);
        hoodpos = 0.235;
    }

    @Override
    public void loop() {
        Tomago.shooter.setFlywheelVelocity(shooterSpeed);
        Tomago.intake.runIntake(intakeSpeed);
        Tomago.intake.runTransfer(transferSpeed);
        Tomago.shooter.setHoodPos(hoodpos);
        Tomago.shooter.setOpenGate();



        telemetry.addData("flywheel power: ", Tomago.shooter.getFlywheelPower());
        telemetry.addData("flywheel velocity:", Tomago.shooter.getCurrentVelocity());
        telemetry.addData("intake speed: ", Tomago.intake.getIntakePower());

        telemetry.update();
    }
}
