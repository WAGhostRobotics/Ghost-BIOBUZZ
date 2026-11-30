package org.firstinspires.ftc.teamcode.components;

public class ShutterCamera {
    /*
    create an object for the shutter camera, and make it recognize the
    positions of all four April tag in 3D space. With the position of
    the April tags, you can now return the position of the robot based
    on the angle at which the April tag is seen. after the x and Y of
    the robot is found, store those values and give it to the follower
    so that we don't rely on April tags the whole time but only when
    relocalization is necessary (have to localize least once during
    the match). assign the points of the four April tag IDs to some x
    interval of the robot and based on what x interval the robot is in,
    the robot is going to aim at the point of that certain April tag id
    and that is how we are going to align the turret.

    after relocalizing and knowing position of the robot, find the
    angle at which the turret should point to with atan2 (look at
    charlie code for reference). assign the target hive based on
    the x interval of the robot. do that in this class.

    there is a 3D map for the April tags based on their unique id
    in limelight, but I have not explored shutter so some things
    might be different.

    all methods, no real assignments
     */
}
