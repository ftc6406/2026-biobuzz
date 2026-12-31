package org.firstinspires.ftc.teamcode;

import android.os.Environment;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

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
    /**
     * Stores the range that the launcher can hit from.
     */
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
     * The software loop runs faster than a human can react, causing the buttons
     * to trigger multiple times for a single press. Using
     * {@link LinearOpMode#sleep(long)} would cause inputs to freeze for both
     * users, which is undesirable.
     */
    private static class InputCooldown {
        /**
         * The cooldown in milliseconds.
         */
        private final int COOLDOWN;
        /**
         * Track the time of the last input.
         */
        private final ElapsedTime LAST_INPUT_TIME;

        private InputCooldown(int cooldown) {
            COOLDOWN = cooldown;
            LAST_INPUT_TIME = new ElapsedTime();
        }

        /**
         * {@return whether the cooldown is over, i.e., at least {@link
         * #COOLDOWN} milliseconds have passed since the last input triggered}
         */
        private boolean isOver() {
            return LAST_INPUT_TIME.milliseconds() >= COOLDOWN;
        }


        /**
         * Check whether the cooldown is over and the given condition is
         * fulfilled. If true, reset the timer and run the given response.
         * Internally uses {@link #isOver()}.
         *
         * @param condition The condition for the input.
         * @param response  The response to run if the input succeeds.
         */
        private void attemptInput(boolean condition, Runnable response) {
            if (isOver() && condition) {
                LAST_INPUT_TIME.reset();
                response.run();
            }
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
     * Track the cooldown of gamepad 1.
     */
    private final InputCooldown GAMEPAD1_COOLDOWN = new InputCooldown(50);
    /**
     * Track the cooldown of gamepad 2.
     */
    private final InputCooldown GAMEPAD2_COOLDOWN = new InputCooldown(50);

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
        /* Set team color and side. */
        // Orange button
        GAMEPAD1_COOLDOWN.attemptInput(
            gamepad1.y, () -> {
                currentConfig.allianceColor = AllianceColor.RED;
                currentConfig.allianceSide = AllianceSide.NEAR;
            }
        );
        // Red button
        GAMEPAD1_COOLDOWN.attemptInput(
            gamepad1.b, () -> {
                currentConfig.allianceColor = AllianceColor.RED;
                currentConfig.allianceSide = AllianceSide.FAR;
            }
        );
        // Green button
        GAMEPAD1_COOLDOWN.attemptInput(
            gamepad1.a, () -> {
                currentConfig.allianceColor = AllianceColor.BLUE;
                currentConfig.allianceSide = AllianceSide.NEAR;
            }
        );
        // Blue button
        GAMEPAD1_COOLDOWN.attemptInput(
            gamepad1.x, () -> {
                currentConfig.allianceColor = AllianceColor.BLUE;
                currentConfig.allianceSide = AllianceSide.FAR;
            }
        );


        // The mode is stateful.
        // If up is pressed, go to the next mode.
        // If down is pressed, go the previous mode.
        Mode[] modeValues = Mode.values();
        GAMEPAD1_COOLDOWN.attemptInput(
            gamepad1.dpad_up,
            () -> currentConfig.mode =
                      modeValues[Math.floorMod(
                          currentConfig.mode.ordinal() + 1,
                          modeValues.length
                      )]
        );
        GAMEPAD1_COOLDOWN.attemptInput(
            gamepad1.dpad_down,
            () -> currentConfig.mode =
                      modeValues[Math.floorMod(
                          currentConfig.mode.ordinal() - 1,
                          modeValues.length
                      )]
        );

        // Set the min and max firing range.
        final double DPAD_SENSITIVITY = 0.5;
        GAMEPAD2_COOLDOWN.attemptInput(
            gamepad2.dpad_left,
            () -> currentConfig.firingRange.minRange -= DPAD_SENSITIVITY
        );
        GAMEPAD2_COOLDOWN.attemptInput(
            gamepad2.dpad_right,
            () -> currentConfig.firingRange.minRange += DPAD_SENSITIVITY
        );
        GAMEPAD2_COOLDOWN.attemptInput(
            gamepad2.dpad_down,
            () -> currentConfig.firingRange.maxRange -= DPAD_SENSITIVITY
        );
        GAMEPAD2_COOLDOWN.attemptInput(
            gamepad2.dpad_up,
            () -> currentConfig.firingRange.maxRange += DPAD_SENSITIVITY
        );

        // Set the maximum horizontal firing distance.
        final double BUMPER_SENSITIVITY = 0.125;
        GAMEPAD2_COOLDOWN.attemptInput(
            gamepad2.left_bumper,
            () -> currentConfig.firingRange.maxHorizontal -= BUMPER_SENSITIVITY
        );
        GAMEPAD2_COOLDOWN.attemptInput(
            gamepad2.right_bumper,
            () -> currentConfig.firingRange.maxHorizontal += BUMPER_SENSITIVITY
        );
    }

    @Override
    public void init() {
        telemetry.addLine("Orange button for near red");
        telemetry.addLine("Red button button for far red");
        telemetry.addLine("Green button for near blue");
        telemetry.addLine("Blue button for far blue");
        telemetry.update();

        GAMEPAD1_COOLDOWN.LAST_INPUT_TIME.reset();
        GAMEPAD2_COOLDOWN.LAST_INPUT_TIME.reset();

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
