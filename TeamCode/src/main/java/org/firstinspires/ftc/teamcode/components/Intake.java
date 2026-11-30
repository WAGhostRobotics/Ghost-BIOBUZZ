package org.firstinspires.ftc.teamcode.components;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Intake {
    DcMotorEx intake, transfer;
    RevColorSensorV3 ball1;
    // TODO: add brushland distance sensors: ball2, ball3, ball4 and configure them
    // TODO: add gobilda lights later... maybe assign

    public Intake (HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class,"transfer");

        intake.setDirection(DcMotorEx.Direction.REVERSE);

        ball1 = hardwareMap.get(RevColorSensorV3.class, "ball1");
        // TODO: add init for distace + color sensors
    }

    public double getDistanceBall1() {
        return ball1.getDistance(DistanceUnit.CM);
    }
    public boolean detectFirstBall(double threshold) {
        double distance = getDistanceBall1();
        return distance > 0 && distance < threshold;
    }

    public void runIntake(double speed) {
        intake.setPower(speed);
    }
    public double getIntakePower() {
       return intake.getPower();
    }

    public void runTransfer(double speed) {
        transfer.setPower(speed);
    }

    public double getTransferPower() {
        return transfer.getPower();
    }
}
