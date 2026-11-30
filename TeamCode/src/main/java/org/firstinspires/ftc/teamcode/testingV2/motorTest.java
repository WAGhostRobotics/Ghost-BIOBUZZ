package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(group = "testing", name = "motor test")
public class motorTest extends OpMode {
    DcMotorEx m;
    @Override
    public void init() {
        m = hardwareMap.get(DcMotorEx.class, "motor");
    }

    @Override
    public void loop() {
        m.setPower(gamepad1.right_stick_y);

        telemetry.addData("motor power: ", m.getPower());
        telemetry.update();
    }
}
