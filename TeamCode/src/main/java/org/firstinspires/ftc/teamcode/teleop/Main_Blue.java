package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.core.Charlie;

@TeleOp (name = "blue teleop")
public class Main_Blue extends Main_Red {

    @Override
    public void init() {
        Charlie.init(hardwareMap,true);
        super.init();
    }

    @Override
    public void loop() {
        super.loop();
    }
}
