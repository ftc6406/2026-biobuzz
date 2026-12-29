package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@Autonomous(name = "Auto")
public class Auto extends CustomLinearOp {
    final static private AutoConfigurator.AutoConfig CONFIG =
        AutoConfigurator.parseConfigFile();

    /**
     * Automatically runs after pressing the "Init" button on the Control Hub
     */
    @Override
    public void runOpMode() {
        super.runOpMode();

        waitForStart();
        if (!opModeIsActive()) {
            return;
        }

        // Create a new timer.
        ElapsedTime elapsedTime = new ElapsedTime();

        // Drive sideways until an AprilTag is found.
        final double DRIVE_POWER = 0.5;
        WHEELS.drive(-DRIVE_POWER, 0, 0);
        elapsedTime.reset();
        boolean aprilTagFound = false;
        while (!aprilTagFound) {
            // Search for AprilTags.
            List<AprilTagDetection> detections = WEBCAM.getAprilTagDetections();
            AprilTagSingleDetection target = WEBCAM.pickBestDetection(
                detections,
                AUTO_CONFIG.getAllianceColor()
                    == AutoConfigurator.AllianceColor.RED
                ? RED_APRILTAG_IDS
                : BLUE_APRILTAG_IDS
            );

            if (target != null) {
                aprilTagFound = true;
            }

            // Abort if an AprilTag has not been found
            // after running for 5 seconds.
            if (getRuntime() > 5) {
                aprilTagFound = true;
            }

            sleep(10);
        }
        double driveTime = elapsedTime.milliseconds();

        // Drive back.
        WHEELS.drive(DRIVE_POWER, 0, 0);
        sleep((long) driveTime);

        // Drive forward.
        try {
            WHEELS.drive(0, -1, 0);
            sleep(700);

        } finally {
            WHEELS.drive(0, 0, 0);
            launcherMotor.setPower(0);
            intakeMotor.setPower(0);
            intakeMotor2.setPower(0);
        }
    }
}
