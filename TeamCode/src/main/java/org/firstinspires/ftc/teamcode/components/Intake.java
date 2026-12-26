package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.teamcode.components.Prism.Color.DEEP_PURPLE;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.components.Prism.Color;
import org.firstinspires.ftc.teamcode.components.Prism.GoBildaPrismDriver;
import org.firstinspires.ftc.teamcode.components.Prism.PrismAnimations;

public class Intake {
    DcMotorEx intake, transfer;
    RevColorSensorV3 ball1;
    DigitalChannel pin0, pin1, pin5, pin4, pin2, pin3;
    GoBildaPrismDriver prism;

    Servo flower;

    private Color currentColor = null;
    private boolean firstBallPresent = false;

    private static final int REQUIRED_READINGS = 3;
    private final boolean[] ballPresent = new boolean[4];
    private final int[] consecutiveChanges = new int[4];

    double flowerUp = 0.245, flowerDown = 0.75;

    public Intake (HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class,"transfer");

        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        ball1 = hardwareMap.get(RevColorSensorV3.class, "ball1");

        pin0 = hardwareMap.digitalChannel.get("pin0");
        pin1 = hardwareMap.digitalChannel.get("pin1");
        pin5 = hardwareMap.digitalChannel.get("pin5");
        pin4 = hardwareMap.digitalChannel.get("pin4");
        pin2 = hardwareMap.digitalChannel.get("pin2");
        pin3 = hardwareMap.digitalChannel.get("pin3");

        pin0.setMode(DigitalChannel.Mode.INPUT);
        pin1.setMode(DigitalChannel.Mode.INPUT);
        pin2.setMode(DigitalChannel.Mode.INPUT);
        pin3.setMode(DigitalChannel.Mode.INPUT);
        pin4.setMode(DigitalChannel.Mode.INPUT);
        pin5.setMode(DigitalChannel.Mode.INPUT);

        prism = hardwareMap.get(GoBildaPrismDriver.class, "prism");
        prism.setStripLength(24);

        flower = hardwareMap.get(Servo.class, "flower");
    }

    public void setPrismColor(Color c) {
        if (c == currentColor) return;
        prism.insertAndUpdateAnimation(
                GoBildaPrismDriver.LayerHeight.LAYER_0,
                new PrismAnimations.Solid(c));
        currentColor = c;
    }
    public void setFlowerUp() {
        flower.setPosition(flowerUp);
    }

    public void setFlowerDown() {
        flower.setPosition(flowerDown);
    }

    public double getDistanceBall1() {
        return ball1.getDistance(DistanceUnit.MM);
    }
    public boolean detectFirstBall() {
        double distance = getDistanceBall1();
        if (distance <= 0) return firstBallPresent;
        if (!firstBallPresent && distance < 36) firstBallPresent = true;
        else if (firstBallPresent && distance > 42) firstBallPresent = false;
        return firstBallPresent;
    }

    public boolean detectSecondBall(){
        return pin0.getState() && pin1.getState();
    }

    public boolean detectThirdBall(){
        return pin5.getState() && pin4.getState();
    }

    public boolean detectFourthBall(){
        return pin2.getState() && pin3.getState();
    }

    public void runIntake(double speed) {
        intake.setPower(speed);
    }
    public double getIntakePower() {
       return intake.getPower();
    }
    public double getIntakeCurrent() {
        return intake.getCurrent(CurrentUnit.MILLIAMPS);
    }

    public void runTransfer(double speed) {
        transfer.setPower(speed);
    }

    public double getTransferPower() {
        return transfer.getPower();
    }

    public boolean intakeFull() {
        return detectFirstBall() && detectSecondBall() && detectThirdBall() && detectFourthBall();
    }

    // Reads each sensor once. A ball's state (present or not) only changes after REQUIRED_READINGS
    // readings in a row disagree with it. Returns the number of balls present.
    public int updateBallCount() {
        boolean[] readings = {
                detectFirstBall(), detectSecondBall(), detectThirdBall(), detectFourthBall()
        };

        int ballCount = 0;
        for (int i = 0; i < readings.length; i++) {
            if (readings[i] == ballPresent[i]) {
                consecutiveChanges[i] = 0;
            } else if (++consecutiveChanges[i] == REQUIRED_READINGS) {
                ballPresent[i] = readings[i];
                consecutiveChanges[i] = 0;
            }

            if (ballPresent[i]) {
                ballCount++;
            }
        }
        return ballCount;
    }

    public void autoIntake() {
        if(intakeFull()) {
            intake.setPower(0);
            transfer.setPower(0);
        } else {
            if(detectFirstBall()) {
                transfer.setPower(0);
            }
            else {
                transfer.setPower(0.8);
            }
            intake.setPower(0.8);
        }
    }
}
