package org.firstinspires.ftc.teamcode.core;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.teamcode.components.Intake;
import org.firstinspires.ftc.teamcode.components.Limelight;
import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.components.ShooterLUT;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Tomago {

    public static Intake intake;
    public static Follower follower;
    public static Shooter shooter;

    public static Limelight limelight;

    public static ShooterLUT interpolation;

    public static Position position;
    public static Orientation orientation;

    public enum Team {RED, BLUE}

    public static Team team;

    public static void init(HardwareMap hardwareMap) {
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        limelight = new Limelight(hardwareMap);
        follower = Constants.create(hardwareMap);
        interpolation = new ShooterLUT();
    }
}
