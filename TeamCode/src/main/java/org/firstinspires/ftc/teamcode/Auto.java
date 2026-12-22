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


        waitForStart();
        if (!opModeIsActive()) return;

        try {
            WHEELS.drive(0, -1, 0);
            sleep(700);
        } finally {
            WHEELS.drive(0, 0, 0);
            launcherMotor.setPower(0);
            intakeMotor.setPower(0);
            intakeMotor2.setPower(0);
        }
        // Drives forward 100.
//        Pose2d startPose = new Pose2d(0.0, 0.0, 0.0);
//        MECANUM_DRIVE.actionBuilder(startPose)
//                     .lineToY(100)
//                     .build();



    }

}