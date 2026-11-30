package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(group = "testing", name = "0.5 servo gamepad")
public class servoPosGamepad extends OpMode {

    Servo s;

    public static double servoPos;

    @Override
    public void init() {

        s = hardwareMap.get(Servo.class, "s");
        servoPos = 0.5;

    }

    @Override
    public void loop() {

        if(gamepad1.dpad_up) {
            servoPos += 0.001;
        }
        if(gamepad1.dpad_down) {
            servoPos -= 0.001;
        }

        s.setPosition(servoPos);


        telemetry.addData("servo position: ", s.getPosition());
        telemetry.update();

    }
}
