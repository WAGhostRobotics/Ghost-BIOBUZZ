package org.firstinspires.ftc.teamcode.components;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

public class Shooter {
    DcMotorEx flywheelRight, flywheelLeft;
    Servo gate, hood, turret1,turret2, turret3;
    double P = 0,I = 0.001,D,F = 0.01;
    PIDFController flywheelPID;
    double targetVelocity, currentVelocity, flywheelError, flywheelPower;

    public Shooter(HardwareMap hardwareMap) {
        flywheelLeft = hardwareMap.get(DcMotorEx.class, "left flywheel");
        flywheelRight = hardwareMap.get(DcMotorEx.class, "right flywheel");

        flywheelLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        flywheelPID = new PIDFController(P,I,D,F);
        flywheelPID.setIntegrationBounds(-10000000, 10000000);
        targetVelocity = 0;

        gate = hardwareMap.get(Servo.class, "gate");
        hood = hardwareMap.get(Servo.class, "hood");
        turret1 = hardwareMap.get(Servo.class, "turret1");
        turret2 = hardwareMap.get(Servo.class, "turret2");
        turret3 = hardwareMap.get(Servo.class, "turret3");
    }

    public void setTargetVelocity(double target){
        targetVelocity = target;
    }

    public void setPIDF(double kP, double kI, double kD, double kF) {
        P = kP;
        I = kI;
        D = kD;
        F = kF;

        flywheelPID.setPIDF(P,I,D,F);
    }
    public double getCurrentVelocity() {
        return flywheelLeft.getVelocity();
    }

    public void flywheelUpdate() {
        currentVelocity = getCurrentVelocity();
        flywheelError = targetVelocity - currentVelocity;

        flywheelPower = flywheelPID.calculate(0, flywheelError);

        flywheelPower = Range.clip(flywheelPower, -1, 1);

        flywheelLeft.setPower(flywheelPower);
        flywheelRight.setPower(flywheelPower);
    }

    public double getFlywheelPower() {
        return flywheelLeft.getPower();
    }

    public double getFlywheelError() {
        return flywheelError;
    }

    public void setGatePos(double pos) {
        gate.setPosition(pos);
    }
    public double getGatePos() {
        return gate.getPosition();
    }

    public void setHoodPos(double pos) {
        hood.setPosition(pos);
    }

    public double getHoodPos() {
        return hood.getPosition();
    }

    public double getTurret1Pos() {
        return turret1.getPosition();
    }

    public double getTurret2Pos() {
        return turret2.getPosition();
    }

    public double getTurret3Pos() {
        return turret3.getPosition();
    }

    public void setTurret1Pos(double pos) {
        turret1.setPosition(pos);
    }

    public void setTurret2Pos(double pos) {
        turret2.setPosition(pos);
    }

    public void setTurret3Pos(double pos) {
        turret3.setPosition(pos);
    }

    public void rotateTurret() {
        /**
         * create an equation that has the turret1 servo position and
         * the angle that the whole turret is facing as the x and
         * y of a linear equation
         *
         * second servo has the same position
         *
         * third servo is the 1-turret1Pos
         */
    }

    public double getTurretAngle(double turret1Pos) {
        return 0;
        /**
         * input turret1Pos in the x of the equation to find the degrees of the whole turret
         */
    }

    public void alignTurret(double robotX, double robotY, double hiveX, double hiveY) {
        /**
         * take the x and y of the robot and the x and y of the target hive and find
         * the angle using atan2. assing target hive  in shutter camera class
         */
    }



}
