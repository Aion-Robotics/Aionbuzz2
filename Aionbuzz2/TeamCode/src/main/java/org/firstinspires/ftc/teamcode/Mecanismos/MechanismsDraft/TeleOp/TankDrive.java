package org.firstinspires.ftc.teamcode.Mecanismos.MechanismsDraft.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;

@Disabled
public class TankDrive extends RepositoryRobot {
    @Override
    public void init(){
        initializerHardware();
        telemetry.addData("Hardware Status", "Registered");
    }

    @Override
    public void loop(){
        // Odometry
        double distance = distanceMeter();
        telemetry.addData("Distance", "%.1f cm", distance);

        moveRobot();
        energyIntake();
        motorShooter();

        }
    }