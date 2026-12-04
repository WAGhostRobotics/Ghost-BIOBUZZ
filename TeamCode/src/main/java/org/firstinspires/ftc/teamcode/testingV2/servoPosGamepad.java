package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(group = "testing", name = "0.5 servo gamepad")
public class servoPosGamepad extends OpMode {

    Servo s1,s2,s3;

    public static double servoPos;

    @Override
    public void init() {

        s1 = hardwareMap.get(Servo.class, "turret1");
        s2 = hardwareMap.get(Servo.class, "turret2");
        s3 = hardwareMap.get(Servo.class, "turret3");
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

        s1.setPosition(servoPos);
        s2.setPosition(servoPos);
        s3.setPosition(servoPos);


        telemetry.addData("turret1 position: ", s1.getPosition());
        telemetry.addData("turret2 position: ", s2.getPosition());
        telemetry.addData("turret3 position: ", s3.getPosition());
        telemetry.update();

        // 0 is .105
        // 90 is .311
        // 180 is .514
        // 270 is .714
        // 360 is .913

    }
}
