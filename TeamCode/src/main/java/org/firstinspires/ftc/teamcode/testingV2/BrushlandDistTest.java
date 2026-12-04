package org.firstinspires.ftc.teamcode.testingV2;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@Autonomous
public class BrushlandDistTest extends OpMode {

    RevColorSensorV3 sensor;

    @Override
    public void init() {
        sensor = hardwareMap.get(RevColorSensorV3.class, "Color");
    }

    @Override
    public void loop() {
        double distance = sensor.getDistance(DistanceUnit.MM);
        telemetry.addData("distance: ", distance);
        telemetry.update();
    }
}
