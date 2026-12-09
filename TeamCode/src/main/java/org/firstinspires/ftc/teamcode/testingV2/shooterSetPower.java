package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Tomago;

@TeleOp
public class shooterSetPower extends OpMode {


    @Override
    public void init() {
        Tomago.init(hardwareMap);
    }

    @Override
    public void loop() {
        Tomago.shooter.setFlywheelSpeed(gamepad1.right_stick_y);

        telemetry.addData("flywheel power: ", Tomago.shooter.getFlywheelPower());
        telemetry.update();
    }
}
