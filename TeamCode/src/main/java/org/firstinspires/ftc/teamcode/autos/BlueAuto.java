package org.firstinspires.ftc.teamcode.autos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.core.Tomago;

@Autonomous(name="BlueAuto - Side A")
public class BlueAuto extends BaseSoloAuto {

    @Override
    public void init() {
        Tomago.team = Tomago.Team.BLUE;
        super.init();
    }
}