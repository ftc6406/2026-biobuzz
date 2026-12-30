package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.AutoConfigurator.AllianceColor;
import org.firstinspires.ftc.teamcode.hardwaresystems.Webcam;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;
import java.util.Set;

/**
 * Camera-only BIOBUZZ test adapted from last season's DECODE test. No
 * drivetrain, launcher, or intake motors are initialized or commanded.
 */
@TeleOp(name = "WebcamAprilTagTest", group = "Test")
public class AprilTagTest extends LinearOpMode {
    private static final Set<Integer> RED_IDS =
            Set.of(30, 31, 32, 33, 34, 35, 36, 37);
    private static final Set<Integer> BLUE_IDS =
            Set.of(38, 39, 40, 41, 42, 43, 44, 45);
    private Webcam webcam;
    private AllianceColor allianceColor = AllianceColor.RED;

    @Override
    public void runOpMode() {
        try {
            // Match the camera name in the active Control Hub configuration.
            webcam = new Webcam(
                    hardwareMap.get(WebcamName.class, "Webcam 1"),
                    new int[]{640, 480},
                    new double[]{0.0, 0.0, 0.0}
            );

            // Only run the AprilTag processor during this test.
            webcam.getVisionPortal()
                    .setProcessorEnabled(webcam.getColorProcessor(), false);
            webcam.setAprilTagDecimation(1.0f);

            // Read detections during INIT without moving the robot.
            while (opModeInInit() && !isStopRequested()) {
                reportDetections();
                sleep(50);
            }

            waitForStart();

            while (opModeIsActive()) {
                reportDetections();
                sleep(50);
            }

        } finally {
            if (webcam != null) {
                webcam.getVisionPortal().close();
            }
        }
    }

    private void reportDetections() {
        // A/B selects blue/red for testing the target filter only.
        if (gamepad1.a) {
            allianceColor = AllianceColor.BLUE;
        }
        if (gamepad1.b) {
            allianceColor = AllianceColor.RED;
        }

        VisionPortal portal = webcam.getVisionPortal();
        telemetry.addData("Camera", portal.getCameraState());
        telemetry.addData("Camera FPS", portal.getFps());

        telemetry.addData(
                "AprilTag Enabled",
                portal.getProcessorEnabled(webcam.getAprilTag())
        );
        telemetry.addData("Alliance filter", allianceColor.name());
        telemetry.addLine("A = blue; B = red (test only)");

        if (portal.getCameraState() != VisionPortal.CameraState.STREAMING) {
            telemetry.addLine("Waiting for camera frames...");
            telemetry.update();
            return;
        }

        List<AprilTagDetection> detections = webcam.getAprilTagDetections();
        telemetry.addData("Tags detected", detections.size());

        for (AprilTagDetection detection : detections) {
            // SDK 12: ID and center are fields of a single tag, not a cluster.
            if (!(detection instanceof AprilTagSingleDetection)) {
                continue;
            }
            AprilTagSingleDetection det = (AprilTagSingleDetection) detection;
            telemetry.addLine(Webcam.getBioBuzzTagName(det.id));

            if (det.center != null) {
                telemetry.addData(
                        "Center",
                        "%.0f, %.0f px",
                        det.center.x,
                        det.center.y
                );
            }

            // Unknown IDs may be visible without valid pose metadata.
            if (det.ftcPose != null) {
                telemetry.addData(
                        "XYZ",
                        "%.1f, %.1f, %.1f in",
                        det.ftcPose.x,
                        det.ftcPose.y,
                        det.ftcPose.z
                );
                telemetry.addData("Range", "%.1f in", det.ftcPose.range);
                telemetry.addData(
                        "Bearing / yaw",
                        "%.1f / %.1f deg",
                        det.ftcPose.bearing,
                        det.ftcPose.yaw
                );
                telemetry.addData(
                        "Elevation",
                        "%.1f deg",
                        det.ftcPose.elevation
                );

            } else {
                telemetry.addLine("ID recognized; pose unavailable");
            }
        }

        AprilTagSingleDetection target = webcam.pickBestDetection(
                detections,
                (allianceColor == AllianceColor.RED) ? RED_IDS : BLUE_IDS
        );
        telemetry.addData(
                "Selected target",
                target == null ? "None" : Webcam.getBioBuzzTagName(target.id)
        );

        telemetry.update();
    }
}
