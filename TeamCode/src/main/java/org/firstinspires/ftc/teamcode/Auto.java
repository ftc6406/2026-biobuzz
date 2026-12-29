package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.AutoConfigurator.AllianceSide;
import org.firstinspires.ftc.teamcode.AutoConfigurator.AutoConfig;
import org.firstinspires.ftc.teamcode.hardwaresystems.Wheels;

@Autonomous(name = "Auto")
public class Auto extends CustomLinearOp {
    final static private AutoConfig CONFIG = AutoConfigurator.parseConfigFile();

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

        if (CONFIG.getAllianceSide() == AllianceSide.NEAR) {
            launcherMotor.setPower(1.0);
            sleep(250);
            WHEELS.driveDistance(36.0, 0.0);
        }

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
