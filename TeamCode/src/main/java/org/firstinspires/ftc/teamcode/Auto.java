package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.AutoConfigurator.AllianceColor;
import org.firstinspires.ftc.teamcode.AutoConfigurator.AllianceSide;
import org.firstinspires.ftc.teamcode.AutoConfigurator.Mode;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@Autonomous(name = "Auto")
public class Auto extends CustomLinearOp {
    private static final double NEAR_SHOOT_STRAFE = 33;

    // Existing TeleOp directions:
    // stick up = negative Y, right trigger = negative X.
    private static final int FORWARD_SIGN = -1;
    private static final int RIGHT_SIGN = -1;

    // Initial estimates from CustomLinearOp.
    // Calibrate both on the actual robot.
    private static final double WHEEL_DIAMETER_INCHES = 4.0;
    private static final double GEAR_RATIO = 1 / 20.0;
    ;
    private static final double FORWARD_CORRECTION = 1.0;
    private static final double STRAFE_CORRECTION = 1.15;

    // Estimated routes: centered between the indicated lines, 18-inch robot.
    // Adjust on the actual field to account for the robot size and wall gaps.
    private static final double WALL_CLEARANCE = 4.0;
    private static final double RED_NEAR_FORWARD = 33.0;
    private static final double RED_NEAR_RIGHT = 52.0;
    private static final double BLUE_NEAR_FORWARD = 33.0;
    private static final double BLUE_NEAR_RIGHT = 52.0;
    private static final double RED_FAR_FORWARD = 79.0;
    private static final double BLUE_FAR_FORWARD = 55.0;

    private static final double DRIVE_POWER = 0.65;
    private static final double STRAFE_POWER = 0.65;
    private static final double TEST_POWER = 0.35;
    private static final double TEST_DISTANCE = 24.0;
    private static final int POSITION_TOLERANCE = 15;
    private static final double STALL_SECONDS = 1.2;
    private static final double AUTO_LIMIT_SECONDS = 28.0;

    // Full Gamepad 2 right trigger, followed by D-pad up to feed.
    private static final double LAUNCHER_POWER = -1.0;
    private static final long FIRST_SHOT_MS = 1000;
    private static final long FEED_MS = 350;
    private static final long BETWEEN_SHOTS_MS = 750;

    private final ElapsedTime autoTime = new ElapsedTime();
    private DcMotor[] driveMotors;
    private double baseTicksPerInch;
    private String status = "Ready";

    /**
     * Automatically runs after pressing the "Init" button on the Control Hub.
     */
    @Override
    public void runOpMode() {
        super.runOpMode();

        final Mode MODE = AUTO_CONFIG.getMode();

        driveMotors = new DcMotor[]{
            WHEELS.getFrontLeftMotor(),
            WHEELS.getFrontRightMotor(),
            WHEELS.getBackLeftMotor(),
            WHEELS.getBackRightMotor()
        };
        baseTicksPerInch =
            driveMotors[0].getMotorType().getTicksPerRev() * GEAR_RATIO / (
                Math.PI * WHEEL_DIAMETER_INCHES
            );

        // Search for our alliance's AprilTags during INIT without moving.
        while (opModeInInit() && !isStopRequested()) {
            telemetry.addData(
                "Starting position",
                "%s %s",
                AUTO_CONFIG.getAllianceColor().name(),
                AUTO_CONFIG.getAllianceSide().name()
            );
            telemetry.addData("Mode", MODE);
            telemetry.addData("Base ticks/in", baseTicksPerInch);
            telemetry.addLine("Verify mode, starting position and clear path.");
            reportAprilTagTarget();
            telemetry.update();
            sleep(100);
        }

        waitForStart();
        autoTime.reset();
        if (!opModeIsActive()) {
            return;
        }

        AllianceSide allianceSide = AUTO_CONFIG.getAllianceSide();
        AllianceColor allianceColor = AUTO_CONFIG.getAllianceColor();

        try {
            if (!Double.isFinite(baseTicksPerInch) || baseTicksPerInch <= 0) {
                status = "Invalid drive motor encoder configuration";
                return;
            }

            boolean success;
            switch (MODE) {
                case FORWARD_TEST:
                    success = driveForward(TEST_DISTANCE, TEST_POWER);
                    break;
                case STRAFE_TEST:
                    success = strafeRight(TEST_DISTANCE, TEST_POWER);
                    break;
                case SHOOT_TEST:
                    success = shootFourPollen();
                    break;
                case PARK_TEST:
                    success = park(allianceColor, allianceSide);
                    break;
                case MATCH:
                    if (allianceSide == AllianceSide.NEAR) {
                        success = strafeRight(NEAR_SHOOT_STRAFE, STRAFE_POWER)
                                      && shootFourPollen()
                                      && park(allianceColor, allianceSide);
                    } else {
                        success = park(allianceColor, allianceSide);
                    }
                    break;
                default:
                    success = false;
            }

            if (success) {
                status = "Complete";
            } else if (!canRun()) {
                status = "Stopped or autonomous time limit reached";
            }

        } finally {
            stopDrive();
            stopLauncherAndIntakes();
            telemetry.addData("Auto", status);
            telemetry.addData("Elapsed seconds", autoTime.seconds());
            telemetry.update();
        }
    }

    private boolean park(
        AllianceColor allianceColor,
        AutoConfigurator.AllianceSide allianceSide
    ) {
        // With our four confirmed headings, right always clears the starting
        // wall.
        if (allianceSide == AllianceSide.FAR) {
            if (!strafeRight(WALL_CLEARANCE, TEST_POWER)) {
                return false;
            }
        }

        if (allianceSide == AllianceSide.NEAR) {
            // Near: move around the outside of the HIVE, then toward loading
            // zone.
            // Red heads left; Blue heads right. Both strafe toward their own
            // zone.
            return driveForward(
                allianceColor == AllianceColor.RED
                ? RED_NEAR_FORWARD
                : BLUE_NEAR_FORWARD, DRIVE_POWER
            ) && strafeRight(
                allianceColor == AllianceColor.RED
                ? RED_NEAR_RIGHT
                : BLUE_NEAR_RIGHT, STRAFE_POWER
            );
        }

        // Far: Red heads toward line 5; Blue heads toward line 1.
        // Both drive forward along their own side to the farther parking spot.
        return driveForward(
            allianceColor == AllianceColor.RED
            ? RED_FAR_FORWARD
            : BLUE_FAR_FORWARD, DRIVE_POWER
        );
    }

    private void reportAprilTagTarget() {
        if (WEBCAM == null) {
            telemetry.addLine("Camera unavailable; using encoder navigation");
            return;
        }

        AllianceColor allianceColor = AUTO_CONFIG.getAllianceColor();

        // Preserve the incoming branch's alliance-specific AprilTag selection.
        List<AprilTagDetection> detections = WEBCAM.getAprilTagDetections();
        AprilTagSingleDetection target = WEBCAM.pickBestDetection(
            detections,
            allianceColor == AllianceColor.RED
            ? RED_APRILTAG_IDS
            : BLUE_APRILTAG_IDS
        );

        telemetry.addData("AprilTags visible", detections.size());
        if (target != null && target.ftcPose != null) {
            telemetry.addData("Alliance target ID", target.id);
            telemetry.addData("Target range", "%.1f in", target.ftcPose.range);
            telemetry.addData(
                "Target bearing / yaw",
                "%.1f / %.1f deg",
                target.ftcPose.bearing,
                target.ftcPose.yaw
            );

        } else {
            telemetry.addLine("No alliance target; using encoder navigation");
        }
    }

    private boolean shootFourPollen() {
        if (!canRun()) {
            return false;
        }

        // Check the alliance target again
        // before shooting from the starting position.
        // Vision is diagnostic only for this version.
        // No tag is required to shoot.
        reportAprilTagTarget();
        telemetry.addLine("Shooting 4 preloaded pollen (timed feed)");
        telemetry.update();

        try {
            strafeRight(33.0, 1.0);
            waitForMotors(driveMotors);

            // The first pollen is already in the launcher.
            stopLauncherAndIntakes();
            launcherMotor.setPower(LAUNCHER_POWER);

            if (!waitActive(FIRST_SHOT_MS)) {
                return false;
            }

            // Feed the remaining three from the transition,
            // one pulse at a time.
            // These powers reproduce Gamepad 2 D-pad up in DriverMode.
            for (int shot = 2; shot <= 4; shot++) {
                telemetry.addData("Feeding pollen", shot);
                telemetry.update();

                intakeMotor.setPower(1.0);
                intakeMotor2.setPower(-1.0);
                if (!waitActive(FEED_MS)) {
                    return false;
                }

                intakeMotor.setPower(0);
                intakeMotor2.setPower(0);
                if (!waitActive(BETWEEN_SHOTS_MS)) {
                    return false;
                }
            }

            return true;

        } finally {
            stopLauncherAndIntakes();
        }
    }

    private boolean driveForward(double inches, double power) {
        double y =
            FORWARD_SIGN * inches * baseTicksPerInch * FORWARD_CORRECTION;
        return moveEncoder(y, y, y, y, power, inches, "Forward");
    }

    private boolean strafeRight(double inches, double power) {
        double x = RIGHT_SIGN * inches * baseTicksPerInch * STRAFE_CORRECTION;
        // Same FL/FR/BL/BR mix as our working MecanumWheels.drive().
        return moveEncoder(x, -x, -x, x, power, inches, "Strafe right");
    }

    private boolean moveEncoder(
        double frontLeft,
        double frontRight,
        double backLeft,
        double backRight,
        double power,
        double inches,
        String label
    ) {
        if (!canRun()) {
            return false;
        }

        double[] offsets = {frontLeft, frontRight, backLeft, backRight};
        int[] targets = new int[4];
        int[] starts = new int[4];
        int[] lastPositions = new int[4];
        double[] lastMovement = new double[4];
        ElapsedTime moveTime = new ElapsedTime();
        double timeout = 2.0 + Math.abs(inches) / 8.0;
        status = label + " " + inches + " in";

        try {
            // Set every target before entering RUN_TO_POSITION.
            for (int i = 0; i < driveMotors.length; i++) {
                DcMotor motor = driveMotors[i];
                motor.setPower(0);
                starts[i] = motor.getCurrentPosition();
                lastPositions[i] = starts[i];
                targets[i] = starts[i] + (int) Math.round(offsets[i]);
                motor.setTargetPosition(targets[i]);
            }

            for (int i = 0; i < driveMotors.length; i++) {
                driveMotors[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
                // RUN_TO_POSITION determines direction from its target.
                driveMotors[i].setPower(
                    Math.abs(power) * -Math.signum(offsets[i]));
            }

            moveTime.reset();
            while (canRun() && moveTime.seconds() < timeout) {
                boolean allReached = true;
                double elapsed = moveTime.seconds();

                for (int i = 0; i < driveMotors.length; i++) {
                    int position = driveMotors[i].getCurrentPosition();
                    int remaining = Math.abs(targets[i] - position);

                    if (Math.abs(position - lastPositions[i]) >= 2) {
                        lastPositions[i] = position;
                        lastMovement[i] = elapsed;
                    }

                    if (remaining > POSITION_TOLERANCE) {
                        allReached = false;
                        if (elapsed - lastMovement[i] > STALL_SECONDS) {
                            status =
                                "Stalled encoder on wheel " + i + " during "
                                    + label;
                            return false;
                        }
                    }
                }

                telemetry.addData("Auto", status);
                telemetry.addData(
                    "Target FL/FR/BL/BR",
                    "%d / %d / %d / %d",
                    targets[0],
                    targets[1],
                    targets[2],
                    targets[3]
                );
                telemetry.addData(
                    "Current FL/FR/BL/BR",
                    "%d / %d / %d / %d",
                    driveMotors[0].getCurrentPosition(),
                    driveMotors[1].getCurrentPosition(),
                    driveMotors[2].getCurrentPosition(),
                    driveMotors[3].getCurrentPosition()
                );
                telemetry.update();

                if (allReached) {
                    return true;
                }
                idle();
            }

            status = canRun() ? "Timed out during " + label : "Auto stopped";
            return false;

        } finally {
            stopDrive();
        }
    }

    private boolean canRun() {
        return opModeIsActive() && !isStopRequested()
                   && autoTime.seconds() < AUTO_LIMIT_SECONDS;
    }

    private boolean waitActive(long milliseconds) {
        ElapsedTime wait = new ElapsedTime();
        while (canRun() && wait.milliseconds() < milliseconds) {
            sleep(10);
        }

        return canRun();
    }

    private void stopDrive() {
        if (driveMotors != null) {
            for (DcMotor motor : driveMotors) {
                motor.setPower(0);
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            }
        }
    }

    private void stopLauncherAndIntakes() {
        launcherMotor.setPower(0);
        intakeMotor.setPower(0);
        intakeMotor2.setPower(0);
    }
}
