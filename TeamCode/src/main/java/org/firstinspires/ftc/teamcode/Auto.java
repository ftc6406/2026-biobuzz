package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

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

        int[] initialPositions;

        // Drive sideways until an AprilTag is found.
        WHEELS.drive(-0.5, 0, 0);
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

            // Abort if an AprilTag has not been found.
            if (getRuntime() > 10) {
                aprilTagFound = true;
            }

            sleep(10);
        }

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
