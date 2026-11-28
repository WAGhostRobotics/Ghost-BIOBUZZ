package org.firstinspires.ftc.teamcode.components;

import com.arcrobotics.ftclib.util.InterpLUT;

import org.firstinspires.ftc.teamcode.core.Charlie;

public class ShooterLUT {
    public static InterpLUT speeds;

    public ShooterLUT() {
        speeds = new InterpLUT();

        speeds.add(36.24,1360);
        speeds.add(39.3,1400);
        speeds.add(42.17,1410);
        speeds.add(43.04,1400);
        speeds.add(59.81,1425);

        speeds.createLUT();
    }

    public double getVelocity(double distance) {
        if (distance > 59.81 || distance < 36.24) {
            return 1360;
        }
        return (int) speeds.get(distance);
    }
}
