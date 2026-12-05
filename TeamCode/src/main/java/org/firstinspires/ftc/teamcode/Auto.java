package org.firstinspires.ftc.teamcode;

import com.acmerobotics.roadrunner.Pose2d;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.hardwaresystems.MecanumWheels;
import org.firstinspires.ftc.teamcode.AutoConfigurator;

@Autonomous(name = "Auto")
public class Auto extends CustomLinearOp {
    final static private AutoConfigurator.AutoConfig CONFIG = AutoConfigurator.parseConfigFile();

    /**
     * Automatically runs after pressing the "Init" button on the Control Hub
     */
    @Override
    public void runOpMode() {
        super.runOpMode();


        WHEELS.drive(0, 1, 0);
        sleep(2000);

        WHEELS.drive(0, 0, 0);
        // Drives forward 100.
//        Pose2d startPose = new Pose2d(0.0, 0.0, 0.0);
//        MECANUM_DRIVE.actionBuilder(startPose)
//                     .lineToY(100)
//                     .build();




    }

}