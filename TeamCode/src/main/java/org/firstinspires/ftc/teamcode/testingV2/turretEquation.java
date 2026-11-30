package org.firstinspires.ftc.teamcode.testingV2;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Shooter;

@Config
@TeleOp(group = "testing", name = "turret equation test")
public class turretEquation extends OpMode {
    Shooter s;
    public static double turret1pos;

    @Override
    public void init() {
        s = new Shooter(hardwareMap);
        turret1pos = 0.5;
    }

    @Override
    public void loop() {
        if(gamepad1.dpad_up) {
            turret1pos +=0.001;
        } else if(gamepad1.dpad_down) {
            turret1pos -=0.001;
        }

        s.setTurret1Pos(turret1pos);
        s.setTurret2Pos(turret1pos);
        s.setTurret3Pos(1-turret1pos);

        telemetry.addData("turret 1 pos: ", s.getTurret1Pos());
        telemetry.addData("turret 2 pos: ", s.getTurret2Pos());
        telemetry.addData("turret 3 pos: ", s.getTurret3Pos());
        telemetry.update();
    }
}
