package org.firstinspires.ftc.teamcode.testingV2;

import static org.firstinspires.ftc.teamcode.core.Tomago.intake;
import static org.firstinspires.ftc.teamcode.core.Tomago.shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp
@Config
public class shooterSetPower extends OpMode {


    public static double shooterSpeed, intakeSpeed, hoodpos, transferSpeed, shootPower;
    @Override
    public void init() {
        Tomago.init(hardwareMap);
        hoodpos = 0.235;
    }

    @Override
    public void loop() {
//        Tomago.shooter.setFlywheelVelocity(shooterSpeed);
        shooter.setFlywheelSpeed(1);

        shooter.setHoodPos(hoodpos);
        if(gamepad1.right_trigger > 0.2) {
            intake.runTransfer(transferSpeed);
        } else {
            intake.runTransfer(0);
        }

        if(gamepad1.left_trigger > 0.2) {
            intake.runIntake(intakeSpeed);
        } else {
            intake.runIntake(0);
        }

        if(gamepad1.left_trigger > 0.2 && gamepad1.right_trigger > 0.2) {
            shooter.setOpenGate();
        } else {
            shooter.setCloseGate();
        }



        telemetry.addData("flywheel power: ", Tomago.shooter.getFlywheelPower());
        telemetry.addData("flywheel velocity:", Tomago.shooter.getCurrentVelocity());
        telemetry.addData("intake speed: ", Tomago.intake.getIntakePower());
        telemetry.addData("transfer speed: ", Tomago.intake.getTransferPower());
        telemetry.addData("hood pos: ", Tomago.shooter.getHoodPos());


        telemetry.update();
    }
}