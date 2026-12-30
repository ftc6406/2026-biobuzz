package org.firstinspires.ftc.teamcode;

import android.os.Environment;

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
    /**
     * Represent the data in {@link #CONFIG_FILE} as enums.
     */
    public static class AutoConfig {
        private final AllianceColor ALLIANCE_COLOR;
        private final AllianceSide ALLIANCE_SIDE;
        private final Mode MODE;

        public AutoConfig(
            AllianceColor allianceColor,
            AllianceSide allianceSide,
            Mode mode
        ) {
            this.ALLIANCE_COLOR = allianceColor;
            this.ALLIANCE_SIDE = allianceSide;
            this.MODE = mode;
        }

        public AutoConfig(
            AllianceColor allianceColor,
            AllianceSide allianceSide
        ) {
            this(allianceColor, allianceSide, Mode.MATCH);
        }

        /**
         * {@return the alliance color stored in {@link #CONFIG_FILE}}
         */
        public AllianceColor getAllianceColor() {
            return ALLIANCE_COLOR;
        }

        /**
         * {@return the alliance side stored in {@link #CONFIG_FILE}}
         */
        public AllianceSide getAllianceSide() {
            return ALLIANCE_SIDE;
        }

        /**
         * {@return the mode stored in {@link #CONFIG_FILE}}
         */
        public Mode getMode() {
            return MODE;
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
     * Track the mode that the robot is currently set to. Set to
     * {@link Mode#MATCH} by default.
     */
    private static Mode mode = Mode.MATCH;

    /**
     * {@return the {@link String} stored in {@link #CONFIG_FILE}}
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
         * Try to split the file to extract the values.
         *
         * If the file has been corrupted or improperly formatted,
         * default to red near.
         */
        try (
            Scanner scanner = new Scanner(new FileReader(CONFIG_FILE))
        ) {
            AllianceColor allianceColor = null;
            AllianceSide allianceSide = null;
            if (scanner.hasNextLine()) {
                String[] values = scanner.nextLine().split(SEPARATOR);
                allianceColor = AllianceColor.valueOf(values[0]);
                allianceSide = AllianceSide.valueOf(values[1]);
            }

            if (scanner.hasNextLine()) {
                mode = Mode.valueOf(scanner.nextLine());
            }

            return new AutoConfig(allianceColor, allianceSide, mode);

        } catch (IndexOutOfBoundsException | FileNotFoundException exception) {
            // Defaults `mode` to `MATCH`.
            return new AutoConfig(AllianceColor.RED, AllianceSide.NEAR);
        }
    }

    /**
     * Listen to user input and write the appropriate enum names to
     * {@link #CONFIG_FILE}.
     */
    public void writeConfigFile() {
        // Do nothing if the driver did not press any buttons.
        if (gamepad1.atRest()) {
            return;
        }

        // Set team color and side.
        String positionString = null;
        if (gamepad1.y || gamepad2.y) {
            // Orange button
            positionString =
                AllianceColor.RED.name() + SEPARATOR + AllianceSide.NEAR.name();

        } else if (gamepad1.b || gamepad2.b) {
            // Red button
            positionString =
                AllianceColor.RED.name() + SEPARATOR + AllianceSide.FAR.name();

        } else if (gamepad1.a || gamepad2.a) {
            // Green button
            positionString = AllianceColor.BLUE.name() + SEPARATOR
                                 + AllianceSide.NEAR.name();

        } else if (gamepad1.x || gamepad2.x) {
            // Blue button
            positionString =
                AllianceColor.BLUE.name() + SEPARATOR + AllianceSide.FAR.name();
        }

        // The mode is stateful.
        // If up is pressed, go to the next mode.
        // If down is pressed, go the previous mode.
        Mode[] modeValues = Mode.values();
        if (gamepad1.dpad_up) {
            mode = modeValues[(mode.ordinal() + 1) % modeValues.length];

        } else if (gamepad1.dpad_down) {
            mode = modeValues[(mode.ordinal() - 1) % modeValues.length];
        }
        telemetry.addData("New mode", mode.name());

        // Write the string to the file.
        try (
            BufferedWriter writer =
                new BufferedWriter(new FileWriter(CONFIG_FILE,
                false
            ))
        ) {
            writer.write(positionString);
            writer.newLine();
            writer.write(mode.name());

        } catch (IOException e) {
            telemetry.addLine(
                "ERROR: FAILED TO WRITE AUTO CONFIG TO " + CONFIG_FILE);
            telemetry.addLine(e.toString());
        }

        telemetry.update();
    }

    @Override
    public void init() {
        telemetry.addLine("Orange button for near red");
        telemetry.addLine("Red button button for far red");
        telemetry.addLine("Green button for near blue");
        telemetry.addLine("Blue button for far blue");
        telemetry.update();

        readConfigFile();
    }

    @Override
    public void loop() {
        telemetry.update();
        AutoConfig fileData = readConfigFile();
        telemetry.addLine("Current config:");
        telemetry.addData(
            "Starting position",
            "%s, %s",
            fileData.ALLIANCE_COLOR,
            fileData.ALLIANCE_SIDE
        );
        telemetry.addData("Mode", "%s", fileData.MODE);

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

        writeConfigFile();
    }
}
