package org.firstinspires.ftc.teamcode;

import android.os.Environment;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.util.List;

@TeleOp(name = "Wheel Calibration")
public class WheelCalibration extends CustomLinearOp {
    /**
     * The directory that all the files are saved to.
     */
    private static final String DIRECTORY =
        Environment.getExternalStorageDirectory().getAbsolutePath() + "/ftc/";
    /**
     * Name of the file, which is inside the directory specified by
     * {@link #DIRECTORY}.
     */
    private static final String CALIBRATION_FILE =
        DIRECTORY + "wheel-calibration.csv";

    /**
     * Keep a running score of the number of ticks per inch for each
     * calibration.
     */
    private List<Double> ticks_per_inch;
    /**
     * How far the robot has driven in inches.
     */
    private double driven_distance = 0.0;

    @Override
    public void runOpMode() {
        super.runOpMode();

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addLine("Press X after driving 2 feet.");

            // Drive at a constant low speed.
            final double WHEEL_POWER = 0.25;

            float vertical = gamepad1.right_stick_y;
            float horizontal = gamepad1.right_trigger - gamepad1.left_trigger;
            float pivot = -gamepad1.left_stick_x;
            if (vertical == 0.0 && horizontal == 0.0 && pivot == 0.0) {
                if (WHEELS != null) {
                    WHEELS.drive(0);
                }

            } else {
                if (WHEELS != null) {
                    WHEELS.drive(
                        Math.signum(horizontal) * WHEEL_POWER,
                        Math.signum(vertical) * WHEEL_POWER,
                        Math.signum(pivot) * WHEEL_POWER
                    );
                }
            }
        }
    }
}