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
    private static final String CONFIG_FILE =
        DIRECTORY + "wheel-calibration.csv";

    private List<Double> ticks_per_inch;

    @Override
    public void runOpMode() {
        super.runOpMode();

        waitForStart();
    }
}