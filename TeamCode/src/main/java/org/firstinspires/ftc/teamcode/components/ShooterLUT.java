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

        velocity.add(31.0528, 2070);
        velocity.add(38.9075, 1985);
        velocity.add(45.9699, 2075);
        velocity.add(55.84, 2150);
        velocity.add(60.8114, 2240);
        velocity.add(70.29, 2220);



//        hoodAngle.createLUT();
        velocity.createLUT();
    }

    public double getVelocity(double distance) {
        if (distance > 59.86 || distance < 41.305) {
            return 2100;
        }
        return velocity.get(distance);
    }

//    public static double getHoodAngle(double distance) {
//        if (distance > 59.81 || distance < 36.24) {
//            return 1360;
//        }
//        return hoodAngle.get(distance);
//    }

}
