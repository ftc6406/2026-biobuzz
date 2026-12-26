package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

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
