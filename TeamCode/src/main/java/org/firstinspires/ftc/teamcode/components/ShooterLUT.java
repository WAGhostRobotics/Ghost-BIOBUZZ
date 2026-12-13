package org.firstinspires.ftc.teamcode.components;

import com.arcrobotics.ftclib.util.InterpLUT;

public class ShooterLUT {
    /*
    interpolation to find the hood angle, and flywheel
    speed of the robot based on the distance from the target hive id
     */

    public static InterpLUT velocity;
    public static InterpLUT hoodAngle;

    public ShooterLUT() {
        velocity = new InterpLUT();
        hoodAngle = new InterpLUT();

        velocity.add(30.9178, 1700);
        velocity.add(40.6587, 1710);
        velocity.add(49.3283, 1765);
        velocity.add(53.57, 1780);

        velocity.createLUT();
    }

    public double getVelocity(double distance) {
        if (distance > 53.57 || distance < 30.9178) {
            return 1760;
        }
        return velocity.get(distance);
    }

}
