package org.firstinspires.ftc.teamcode.components;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.components.Prism.Color;
import org.firstinspires.ftc.teamcode.components.Prism.GoBildaPrismDriver;
import org.firstinspires.ftc.teamcode.components.Prism.PrismAnimations;

public class Intake {
    DcMotorEx intake, transfer;
    RevColorSensorV3 ball1;
    DigitalChannel pin6, pin7, pin5, pin4, pin2, pin3;
    GoBildaPrismDriver prism;

    private Color currentColor = null;
    private boolean firstBallPresent = false;

    public Intake (HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class,"transfer");

        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        ball1 = hardwareMap.get(RevColorSensorV3.class, "ball1");
        pin6 = hardwareMap.digitalChannel.get("pin6");
        pin7 = hardwareMap.digitalChannel.get("pin7");
        pin5 = hardwareMap.digitalChannel.get("pin5");
        pin4 = hardwareMap.digitalChannel.get("pin4");
        pin2 = hardwareMap.digitalChannel.get("pin2");
        pin3 = hardwareMap.digitalChannel.get("pin3");

        prism = hardwareMap.get(GoBildaPrismDriver.class, "prism");
        prism.setStripLength(24);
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
        return pin6.getState() && pin7.getState();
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

    //2800 milliamps
    // 36

    public void automaticIntake(double intakePwr, double transferPwr) {

        if (!detectFirstBall() && !detectSecondBall() && !detectThirdBall() && !detectFourthBall()) {
            runIntake(intakePwr);
            runTransfer(transferPwr);
            setPrismColor(Color.WHITE);
        } else if(detectFirstBall() && !detectSecondBall() && !detectThirdBall() && !detectFourthBall()) {
            runIntake(intakePwr);
            runTransfer(transferPwr);
            setPrismColor(Color.DEEP_PURPLE);
        } else if(detectFirstBall() && detectSecondBall() && !detectThirdBall() && !detectFourthBall()) {
            runIntake(intakePwr);
            runTransfer(0);
            setPrismColor(Color.ORCHID);
        } else if (detectFirstBall() && detectSecondBall() && detectThirdBall() && !detectFourthBall()) {
            runIntake(intakePwr);
            runTransfer(0);
            setPrismColor(Color.BRONZE);
        } else if (detectFirstBall() && detectSecondBall() && detectThirdBall() && detectFourthBall()) {
            runIntake(0);
            runTransfer(0);
            setPrismColor(Color.GOLD);
        }
    }

    private void setPrismColor(Color c) {
        if (c == currentColor) return;
        prism.insertAndUpdateAnimation(
                GoBildaPrismDriver.LayerHeight.LAYER_0,
                new PrismAnimations.Solid(c));
        currentColor = c;
    }
}
