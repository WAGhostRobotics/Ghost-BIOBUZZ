package org.firstinspires.ftc.teamcode.components;

import com.arcrobotics.ftclib.util.InterpLUT;

public class ShooterLUT {
    /*
    interpolation to find the hood angle, and flywheel
    speed of the robot based on the distance from the target hive id
     */

    public static InterpLUT velocity;
    public static InterpLUT hoodAngle;

    public static InterpLUT transferSpeed;

    public ShooterLUT() {
        velocity = new InterpLUT();
        hoodAngle = new InterpLUT();
        transferSpeed = new InterpLUT();
//
        velocity.add(67.8078, 1580); hoodAngle.add(67.8078, 0.3876); transferSpeed.add(67.8078,0.8);
        velocity.add(21.013, 1400); hoodAngle.add(21.013, 0.71); transferSpeed.add(21.013,0.97);
        velocity.add(22.506, 1380); hoodAngle.add(22.506, 0.677); transferSpeed.add(22.506,0.97);
        velocity.add(24.226, 1380); hoodAngle.add(24.226, 0.655); transferSpeed.add(24.226,1);
        velocity.add(26.128, 1390); hoodAngle.add(26.128, 0.635); transferSpeed.add(26.128,1);
        velocity.add(28.005, 1410); hoodAngle.add(28.005, 0.625); transferSpeed.add(28.005,0.92);
        velocity.add(30.070, 1430); hoodAngle.add(30.070, 0.59); transferSpeed.add(30.070,0.9175);
        velocity.add(32.093, 1430); hoodAngle.add(32.093, 0.575); transferSpeed.add(32.093,0.9175);
        velocity.add(34.011, 1430); hoodAngle.add(34.011, 0.575); transferSpeed.add(34.011,0.9175);




//        velocity.createLUT();
//        hoodAngle.createLUT();
//        transferSpeed.createLUT();

    }

    public double getVelocity(double distance) {
        if (distance > 53.57 || distance < 30.9178) {
            return 1760;
        }
        return velocity.get(distance);
    }

}
