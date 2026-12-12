package org.firstinspires.ftc.teamcode.core;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.components.Intake;
import org.firstinspires.ftc.teamcode.components.Limelight;
import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.components.ShooterLUT;
import org.firstinspires.ftc.teamcode.components.alignment.Align;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Charlie {

    public static Intake intake;
    public static Shooter shooter;
    public static Follower follower;
    public static Limelight limelight;
    public static ShooterLUT interpolation;

    public static Align alignRobot;


    public static void init(HardwareMap hardwareMap, boolean blue) {

        follower = Constants.create(hardwareMap);

        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        interpolation = new ShooterLUT();
        limelight = new Limelight(hardwareMap);

        alignRobot = new Align(blue, hardwareMap);
    }
}
