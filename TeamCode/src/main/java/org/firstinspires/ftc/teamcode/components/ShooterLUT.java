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
        velocity.add(67.8078, 1620); hoodAngle.add(67.8078, 0.3876); transferSpeed.add(67.8078,0.8);
        velocity.add(21.013, 1400); hoodAngle.add(21.013, 0.71); transferSpeed.add(21.013,0.97);
        velocity.add(22.506, 1380); hoodAngle.add(22.506, 0.677); transferSpeed.add(22.506,0.97);
        velocity.add(24.226, 1380); hoodAngle.add(24.226, 0.655); transferSpeed.add(24.226,1);
//        velocity.add(6,7); hoodAngle.add(6,7);

//        velocity.createLUT();
//        hoodAngle.createLUT();

    }

    public double getVelocity(double distance) {
        if (distance > 53.57 || distance < 30.9178) {
            return 1760;
        }
        return velocity.get(distance);
    }

}
