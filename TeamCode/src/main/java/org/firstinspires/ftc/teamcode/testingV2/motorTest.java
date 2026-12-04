package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(group = "testing", name = "motor test")
public class motorTest extends OpMode {
    DcMotorEx m;
    @Override
    public void init() {
        m = hardwareMap.get(DcMotorEx.class, "intake");
    }

    @Override
    public void loop() {

        if(gamepad1.right_trigger>0.02) {
            m.setPower(-0.8);
        }
        else {
            m.setPower(0);
        }

        telemetry.addData("motor power: ", m.getPower());
        telemetry.addData("motor current: ", m.getCurrent(CurrentUnit.MILLIAMPS));
        telemetry.update();
    }
}
