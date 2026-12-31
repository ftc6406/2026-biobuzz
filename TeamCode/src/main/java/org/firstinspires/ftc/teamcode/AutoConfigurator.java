package org.firstinspires.ftc.teamcode;

import android.os.Environment;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Set the robot's initial state and actions before running {@link Auto}.
 */
@TeleOp(name = "AutoConfigurator")
public class AutoConfigurator extends OpMode {
    public static class FiringRange {
        private double minRange;
        private double maxRange;
        private double maxHorizontal;

        public FiringRange() {
            minRange = 0.0;
            maxRange = 0.0;
            maxHorizontal = 0.0;
        }

        public FiringRange(
            double minRange,
            double maxRange,
            double maxHorizontal
        ) {
            this.minRange = minRange;
            this.maxRange = maxRange;
            this.maxHorizontal = maxHorizontal;
        }

        public double getMinRange() {
            return minRange;
        }

        public double getMaxRange() {
            return maxRange;
        }

        public double getMaxHorizontal() {
            return maxHorizontal;
        }
    }

    /**
     * Represent the data in {@link #CONFIG_FILE} as enums.
     */
    public static class AutoConfig {
        /**
         * Stores three elements: [min range, max range, max horizontal]
         */
        private final FiringRange firingRange;
        private AllianceColor allianceColor;
        private AllianceSide allianceSide;
        private Mode mode;

        public AutoConfig(
            AllianceColor allianceColor,
            AllianceSide allianceSide,
            Mode mode,
            FiringRange firingRange
        ) {
            this.allianceColor = allianceColor;
            this.allianceSide = allianceSide;
            this.mode = mode;
            this.firingRange = firingRange;
        }

        public AutoConfig(
            AllianceColor allianceColor,
            AllianceSide allianceSide,
            Mode mode
        ) {
            this(
                allianceColor,
                allianceSide,
                mode,
                new FiringRange(0.0, 0.0, 0.0)
            );
        }

        public AutoConfig(
            AllianceColor allianceColor,
            AllianceSide allianceSide
        ) {
            this(allianceColor, allianceSide, Mode.MATCH);
        }

        public AutoConfig() {
            this(AllianceColor.RED, AllianceSide.NEAR);
        }

        /**
         * {@return the alliance color stored in {@link #CONFIG_FILE}}
         */
        public AllianceColor getAllianceColor() {
            return allianceColor;
        }

        /**
         * {@return the alliance side stored in {@link #CONFIG_FILE}}
         */
        public AllianceSide getAllianceSide() {
            return allianceSide;
        }

        /**
         * {@return the mode stored in {@link #CONFIG_FILE}}
         */
        public Mode getMode() {
            return mode;
        }

        /**
         * {@return the minimum and maximum firing distances}
         */
        public FiringRange getFiringRange() {
            return firingRange;
        }
    }

    /**
     * Store whether the robot is on the red or blue alliance.
     */
    public enum AllianceColor {
        RED,
        BLUE
    }

    /**
     * Store whether the robot is on the far or near side.
     */
    public enum AllianceSide {
        FAR,
        NEAR
    }

    /**
     * What mode to run {@link Auto} in.
     */
    public enum Mode {
        FORWARD_TEST,
        STRAFE_TEST,
        SHOOT_TEST,
        PARK_TEST,
        MATCH
    }

    /**
     * The directory that all the files are saved to.
     */
    private static final String DIRECTORY =
        Environment.getExternalStorageDirectory().getAbsolutePath() + "/ftc/";
    /**
     * Name of the config file, which is inside the directory specified by
     * {@link #DIRECTORY}.
     */
    private static final String CONFIG_FILE = DIRECTORY + "config.csv";
    /**
     * The separator used in {@link #CONFIG_FILE}.
     */
    private static final String SEPARATOR = ",";

    /**
     * Track the state that the robot is currently set to.
     */
    private static AutoConfig currentConfig;

    /**
     * Track the D-pad up to slow down the input frequency.
     */
    private boolean previousDpadUp = false;
    /**
     * Track the D-pad down to slow down the input frequency.
     */
    private boolean previousDpadDown = false;

    /**
     * {@return the file path stored in {@link #CONFIG_FILE}}
     */
    public static String getConfigFile() {
        return CONFIG_FILE;
    }

    /**
     * Read the data stored in {@link #CONFIG_FILE} and instantiate an
     * {@link AutoConfig} object to store the information.
     *
     * @return An {@link AutoConfig} instance representing the data in
     * {@link #CONFIG_FILE}.
     */
    public static AutoConfig readConfigFile() {
        /*
         * Extract values from the files.
         * If it fails, fall back to the defaults.
         */
        // Default values.
        AllianceColor allianceColor = AllianceColor.RED;
        AllianceSide allianceSide = AllianceSide.NEAR;
        Mode mode = Mode.MATCH;
        FiringRange firingRange = new FiringRange();
        try (
            Scanner scanner = new Scanner(new FileReader(CONFIG_FILE))
        ) {
            // Reda the starting position.
            if (scanner.hasNextLine()) {
                String[] values = scanner.nextLine().split(SEPARATOR);
                allianceColor = AllianceColor.valueOf(values[0]);
                allianceSide = AllianceSide.valueOf(values[1]);
            }

            // Read what mode to run.
            if (scanner.hasNextLine()) {
                mode = Mode.valueOf(scanner.nextLine());
            }

            // Read the firing range.
            if (scanner.hasNextLine()) {
                String[] values = scanner.nextLine().split(SEPARATOR);
                firingRange.minRange = Double.parseDouble(values[0]);
                firingRange.maxRange = Double.parseDouble(values[1]);
                firingRange.maxHorizontal = Double.parseDouble(values[1]);
            }

        } catch (IllegalArgumentException | IndexOutOfBoundsException |
                 FileNotFoundException ignored) {
        }

        return new AutoConfig(allianceColor, allianceSide, mode, firingRange);
    }

    /**
     * Listen to user input and update {@link #currentConfig} to match.
     */
    public void updateCurrentConfig() {
        // Set team color and side.
        if (gamepad1.y || gamepad2.y) {
            // Orange button
            currentConfig.allianceColor = AllianceColor.RED;
            currentConfig.allianceSide = AllianceSide.NEAR;

        } else if (gamepad1.b || gamepad2.b) {
            // Red button
            currentConfig.allianceColor = AllianceColor.RED;
            currentConfig.allianceSide = AllianceSide.FAR;

        } else if (gamepad1.a || gamepad2.a) {
            // Green button
            currentConfig.allianceColor = AllianceColor.BLUE;
            currentConfig.allianceSide = AllianceSide.NEAR;

        } else if (gamepad1.x || gamepad2.x) {
            // Blue button
            currentConfig.allianceColor = AllianceColor.BLUE;
            currentConfig.allianceSide = AllianceSide.FAR;
        }

        // The mode is stateful.
        // If up is pressed, go to the next mode.
        // If down is pressed, go the previous mode.
        Mode[] modeValues = Mode.values();

        if (gamepad1.dpad_up && !previousDpadUp) {
            currentConfig.mode =
                modeValues[Math.floorMod(
                    currentConfig.mode.ordinal() + 1,
                    modeValues.length
                )];

        } else if (gamepad1.dpad_down && !previousDpadDown) {
            currentConfig.mode =
                modeValues[Math.floorMod(
                    currentConfig.mode.ordinal() - 1,
                    modeValues.length
                )];
        }

        previousDpadUp = gamepad1.dpad_up;
        previousDpadDown = gamepad1.dpad_down;

        // Set the min and max firing range.
        final double DPAD_SENSITIVITY = 1.0;
        if (gamepad2.dpad_left) {
            currentConfig.firingRange.minRange -= DPAD_SENSITIVITY;
        } else if (gamepad2.dpad_right) {
            currentConfig.firingRange.minRange += DPAD_SENSITIVITY;
        }
        if (gamepad2.dpad_down) {
            currentConfig.firingRange.maxRange -= DPAD_SENSITIVITY;
        } else if (gamepad2.dpad_up) {
            currentConfig.firingRange.maxRange += DPAD_SENSITIVITY;
        }

        // Set the maximum horizontal firing distance.
        final double BUMPER_SENSITIVITY = 0.01;
        if (gamepad2.left_bumper) {
            currentConfig.firingRange.maxHorizontal -= BUMPER_SENSITIVITY;
        } else if (gamepad2.right_bumper) {
            currentConfig.firingRange.maxHorizontal += BUMPER_SENSITIVITY;
        }
    }

    @Override
    public void init() {
        telemetry.addLine("Orange button for near red");
        telemetry.addLine("Red button button for far red");
        telemetry.addLine("Green button for near blue");
        telemetry.addLine("Blue button for far blue");
        telemetry.update();

        // If the directory and file do not exist, create them.
        try {
            File directory = new File(DIRECTORY);
            if (directory.mkdirs()) {
                telemetry.addLine("Directory `" + DIRECTORY + "` created.");
            }

            File file = new File(CONFIG_FILE);
            if (file.createNewFile()) {
                telemetry.addLine("File `" + CONFIG_FILE + "` created.");
            }

        } catch (IOException e) {
            telemetry.addLine(e.getMessage());
        }

        currentConfig = readConfigFile();
    }

    @Override
    public void loop() {
        telemetry.update();
        telemetry.addLine("Current config:");
        telemetry.addData(
            "Starting position",
            "%s, %s",
            currentConfig.allianceColor,
            currentConfig.allianceSide
        );
        telemetry.addData("Mode", "%s", currentConfig.mode);
        telemetry.addData(
            "Firing range (min, max, hor):",
            "%.3f, %.3f, %.3f in",
            currentConfig.firingRange.minRange,
            currentConfig.firingRange.maxRange,
            currentConfig.firingRange.maxHorizontal
        );

        updateCurrentConfig();
    }

    @Override
    public void stop() {
        // Write the string to the file.
        try (
            BufferedWriter writer =
                new BufferedWriter(new FileWriter(CONFIG_FILE,
                false
            ))
        ) {
            writer.write(
                currentConfig.allianceColor + "," + currentConfig.allianceSide);
            writer.newLine();
            writer.write(currentConfig.mode.name());
            writer.newLine();
            writer.write(currentConfig.firingRange.minRange + ","
                             + currentConfig.firingRange.maxRange + ","
                             + currentConfig.firingRange.maxHorizontal);
            telemetry.addLine("Saved configuration to file.");

        } catch (IOException e) {
            telemetry.addLine(
                "ERROR: FAILED TO WRITE AUTO CONFIG TO " + CONFIG_FILE + "!");
            telemetry.addLine(e.toString());
        }
    }
}
