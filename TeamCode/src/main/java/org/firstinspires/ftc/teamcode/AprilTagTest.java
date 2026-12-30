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

<<<<<<< HEAD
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
=======
    @SuppressLint("DefaultLocale")
    private void printAllAprilTags() {
        // Step through the list of detections and display info for each one.
        for (AprilTagDetection detection : WEBCAM.getAprilTagDetections()) {
            AprilTagSingleDetection target;
            if (detection instanceof AprilTagSingleDetection) {
                target = (AprilTagSingleDetection) detection;
            } else {
                continue;
            }

            if (target.ftcPose != null) {
                telemetry.addLine(String.format(
                    "\n==== (ID %d) %s",
                    target.id,
                    target.metadata.name
                ));
                telemetry.addLine(String.format(
                    "XYZ %6.1f %6.1f %6.1f  (inch)",
                    detection.ftcPose.x,
                    detection.ftcPose.y,
                    detection.ftcPose.z
                ));
                telemetry.addLine(String.format(
                    "PRY %6.1f %6.1f %6.1f  (deg)",
                    detection.ftcPose.pitch,
                    detection.ftcPose.roll,
                    detection.ftcPose.yaw
                ));
                telemetry.addLine(String.format(
                    "RBE %6.1f %6.1f %6.1f  (inch, deg, deg)",
                    detection.ftcPose.range,
                    detection.ftcPose.bearing,
                    detection.ftcPose.elevation
                ));

            } else {
                telemetry.addLine("ID recognized; pose unavailable");
            }
        }   // end for() loop
    }

    private void driveToTargetAprilTag(int targetId) {
        // Step through the list of detections and find the target AprilTag
        for (AprilTagDetection detection : WEBCAM.getAprilTagDetections()) {
            AprilTagSingleDetection target;
            if (detection instanceof AprilTagSingleDetection) {
                target = (AprilTagSingleDetection) detection;
            } else {
                continue;
            }

            if (target.ftcPose != null && target.id == targetId) {
                WHEELS.drive(1);

            } else {
                WHEELS.drive(0);
            }
        } // end for() loop
    }

    public void initWheels() {
        /*
         * Define wheels system hardware here. To make the robot
         * configuration less brittle, try several common hardware names for
         * each motor. Update the candidate lists to match your team's
         * naming conventions. If none of the candidate names are found,
         * an IllegalArgumentException will be thrown and caught below.
         */
        DcMotor frontLeftMotor;
        DcMotor frontRightMotor;
        DcMotor backLeftMotor;
        DcMotor backRightMotor;
        try {
            frontLeftMotor =
                pickMotor("frontLeftWheel", "frontLeft", "lf", "leftFront");
            frontRightMotor =
                pickMotor("frontRightWheel", "frontRight", "rf", "rightFront");
            backLeftMotor =
                pickMotor("backLeftWheel", "backLeft", "lb", "leftBack");
            backRightMotor =
                pickMotor("backRightWheel", "backRight", "rb", "rightBack");

        } catch (IllegalArgumentException e) {
            telemetry.addLine("ERROR: Unable to find one or more drive motors. "
                                  + "Check that the motor names in initWheels"
                                  + "() match your " + "robot configuration.");
            telemetry.addLine(e.getMessage());
>>>>>>> 8b8c0e985d8be1f31b2cc2a0e328dec8de1fc46b
            telemetry.update();
            return;
        }

<<<<<<< HEAD
        List<AprilTagDetection> detections = webcam.getAprilTagDetections();
        telemetry.addData("Tags detected", detections.size());
=======
        // Approximately measured from the CAD model in inches
        double wheelCircumference = 4.0 * Math.PI;
        double gearRatio = 1.0;
        double ticksPerInch =
            frontLeftMotor.getMotorType().getTicksPerRev() * gearRatio
                / wheelCircumference;
>>>>>>> 8b8c0e985d8be1f31b2cc2a0e328dec8de1fc46b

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
<<<<<<< HEAD

        AprilTagSingleDetection target = webcam.pickBestDetection(
            detections,
            (allianceColor == AllianceColor.RED) ? RED_IDS : BLUE_IDS
        );
        telemetry.addData(
            "Selected target",
            target == null ? "None" : Webcam.getBioBuzzTagName(target.id)
        );

        telemetry.update();
=======
        throw new IllegalArgumentException(
            "Unable to find a hardware device with names "
                + java.util.Arrays.toString(candidates));
    }

    @Override
    public void runOpMode() {
        int[] resolution = {640, 480};

        initWheels();
        WEBCAM = new Webcam(
            hardwareMap.get(WebcamName.class, "Webcam 1"),
            resolution
        );

        waitForStart();

        int targetId = 16;

        while (opModeIsActive()) {
            List<AprilTagDetection> currentDetections =
                WEBCAM.getAprilTag().getDetections();
            telemetry.addData("# AprilTags Detected", currentDetections.size());

            driveToTargetAprilTag(targetId);

            // Add "key" information to telemetry
            telemetry.addLine(
                "\nkey:\nXYZ = X (Right), Y (Forward), Z (Up) " + "dist.");
            telemetry.addLine("PRY = Pitch, Roll & Yaw (XYZ Rotation)");
            telemetry.addLine("RBE = Range, Bearing & Elevation");

            telemetry.update();
        }
>>>>>>> 8b8c0e985d8be1f31b2cc2a0e328dec8de1fc46b
    }
}
