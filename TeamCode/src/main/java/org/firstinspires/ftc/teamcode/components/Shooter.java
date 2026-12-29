package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_A3;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B1;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B2;
import static org.firstinspires.ftc.teamcode.components.GoalCoordinates.HIVE_B3;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Shooter {
    DcMotorEx flywheelRight, flywheelLeft;
    Servo gate, hood, turret1,turret2, turret3;
    double P = 0.004, I = 0.0001, D = 0, F = 0.065;

     double kS = 0.05;             // power needed to overcome friction
     double kV = 0.00034;          // power per tick/s of target velocity
     double kPHold = 0.002;        // small correction near the target
     double bangBangRange = 80;    // ticks/s
     double overshootScale = 0.5;  // fraction of holding power when too fast

    static final double V_ref = 12.9; //max voltage for consistent pid, the scaling correction applies for above this voltage
    static final double V_ease = 0.6; //voltage tracking easing constant
    static final double V_mid = 12.5;
    public double V_correction;
    VoltageSensor battery;
    double volts;
    ElapsedTime voltTimer = new ElapsedTime();

    PIDFController flywheelPID;
    double targetVelocity, currentVelocity, flywheelError, flywheelPower;
    Pose targetHive;
    double targetAngle, robotTargetHeading, turret1Pos;

    public double openGate = 0.5;

    public double backlash = 0.006;
    double closeGate = 0.42;

     double lastCommandedTurretPos = -1.0;
     double currentSmoothedPos = 0.5;
     static final double TURRET_DEADBAND = 0.003;   // ~1.3 degrees; prevents micro-buzzing current draw
     static final double MAX_STEP_PER_LOOP = 0.04;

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

        battery = hardwareMap.voltageSensor.iterator().next();
        volts = Range.clip(battery.getVoltage(),10,14.5);
    }

    public double getVolts(){return volts;}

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

    public void setFusionGains(double s, double v, double p, double range, double scale) {
        kS = s;
        kV = v;
        kPHold = p;
        bangBangRange = range;
        overshootScale = scale;
    }
    public double getCurrentVelocity() {
        return flywheelLeft.getVelocity();
    }

    public void flywheelUpdate() {
        currentVelocity = getCurrentVelocity();
        flywheelError = targetVelocity - currentVelocity;

        flywheelPower = flywheelPID.calculate(currentVelocity, targetVelocity);

        if(voltTimer.milliseconds() > 100){
            volts += 0.3 * (Range.clip(battery.getVoltage(),10,14.5) - volts);
            voltTimer.reset();
        }
        if(volts > V_ref){
            double t = Range.clip((volts - V_ref) / V_ease, 0, 1);
            double V_eff = V_ref - t * (V_ref - V_mid);
            V_correction = V_eff / volts;
            flywheelPower *= V_correction;
        }

        flywheelPower = Range.clip(flywheelPower, -1, 1);

        flywheelLeft.setPower(flywheelPower);
        flywheelRight.setPower(flywheelPower);
    }

    public void setFlywheelSpeed(double power) {
        flywheelLeft.setPower(power);
        flywheelRight.setPower(power);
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

    public void setOpenGate() {
        gate.setPosition(openGate);
    }

    public void setCloseGate() {
        gate.setPosition(closeGate);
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
        turret1.setPosition(pos + backlash);
    }

    public void setTurret2Pos(double pos) {
        turret2.setPosition(pos - backlash);
    }

    public void setTurret3Pos(double pos) {
        turret3.setPosition(pos);
    }


    public void setTargetHive(double robotY){
        if(robotY < 72.000){
            targetHive = HIVE_A2;
        }else{
            targetHive = HIVE_B2;
        }
    }
    public void setTargetHive(double robotX, double robotY) {
        if(robotY < 72.000) {
            if(robotX<46.75) targetHive = HIVE_A3;
            else if(robotX>=46.75 && robotX <=94.75) targetHive = HIVE_A2;
            else if(robotX > 94.75) targetHive = HIVE_A1;
        } else {
            if(robotX<46.75) targetHive = HIVE_B3;
            else if(robotX >=46.75 && robotX <= 94.75) targetHive = HIVE_B2;
            else if(robotX > 94.75) targetHive = HIVE_B1;
        }
    }

    public Pose getTargetHive() {
        return targetHive;
    }

    // Call ONCE to jump directly to a specific angle in degrees
    public void rotateTurret(double robotX, double robotY, double robotHeading) {
        if (targetHive == null) return;

        robotTargetHeading = Math.toDegrees(Math.atan2(
                targetHive.y() - robotY,
                targetHive.x() - robotX));

        targetAngle = robotTargetHeading - Math.toDegrees(robotHeading);
        targetAngle += 180;
        targetAngle = ((targetAngle % 360) + 360) % 360;

        double rawTargetPos = (-0.00224444 * targetAngle) + 0.9044;
        rawTargetPos = Range.clip(rawTargetPos, 0.05, 0.95);

        // Initialize smoothed position on first call
        if (lastCommandedTurretPos < 0) {
            currentSmoothedPos = rawTargetPos;
        }

        // Slew-rate limit: prevents sudden current slam when crossing 0/360 degrees
        double delta = rawTargetPos - currentSmoothedPos;
        if (Math.abs(delta) > MAX_STEP_PER_LOOP) {
            currentSmoothedPos += Math.copySign(MAX_STEP_PER_LOOP, delta);
        } else {
            currentSmoothedPos = rawTargetPos;
        }

        turret1Pos = currentSmoothedPos;

        // Only write to the Servo Hub if the turret actually needs to move beyond the deadband
        if (Math.abs(turret1Pos - lastCommandedTurretPos) >= TURRET_DEADBAND) {
            turret1.setPosition(turret1Pos);
            turret2.setPosition(turret1Pos);
            turret3.setPosition(1.0 - turret1Pos);

            lastCommandedTurretPos = turret1Pos;
        }
    }
    public double getRobotTargetHeading() {
        return robotTargetHeading;
    }

    public double getTurretAngle() {
        return targetAngle;
    }

    public double getTargetTurretPos() {
        return turret1Pos;
    }

    public double getDistanceToTargetHive(Pose robotPose) {
        return robotPose.distance(targetHive);
    }

    public void resetTurretSmoothing() {
        lastCommandedTurretPos = -1.0;
    }

    public void resetPID() {
        flywheelPID.reset();
    }

    public void setFlywheelVelocity(double v) {
        flywheelLeft.setVelocity(v);
        flywheelRight.setVelocity(v);
    }

    public void flywheelFusionUpdate() {
        currentVelocity = getCurrentVelocity();
        flywheelError = targetVelocity - currentVelocity;

        double holdPower = kS + kV * targetVelocity;

        if (flywheelError > bangBangRange) {
            flywheelPower = 1;                             // far too slow: full power
        } else if (flywheelError < -bangBangRange) {
            flywheelPower = holdPower * overshootScale;   // far too fast: less power, never negative
        } else {
            flywheelPower = holdPower + kPHold * flywheelError;
        }

        flywheelPower = Range.clip(flywheelPower, 0, 1);

        flywheelLeft.setPower(flywheelPower);
        flywheelRight.setPower(flywheelPower);
    }

}
