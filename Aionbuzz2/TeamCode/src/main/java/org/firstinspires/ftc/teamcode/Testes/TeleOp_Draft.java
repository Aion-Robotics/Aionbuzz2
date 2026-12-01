package org.firstinspires.ftc.teamcode.Testes;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Mecanismos.MechanismsDraft.TeleOp.FlorSubsystem;
import org.firstinspires.ftc.teamcode.Repository.IntakeTransferController;
import org.firstinspires.ftc.teamcode.Repository.Movimentacao;
import org.firstinspires.ftc.teamcode.Repository.ShooterController;

@Disabled
@TeleOp(name = "TestTeleOp", group = "TeleOp")
public class TeleOp_Draft extends OpMode {
    Movimentacao drive;
    FlorSubsystem flor;
    IntakeTransferController intakeTransfer;
    ShooterController shooter;

    @Override
    public void init() {
        drive = new Movimentacao(hardwareMap);
        shooter = new ShooterController(hardwareMap);
        flor = new FlorSubsystem(hardwareMap);
        intakeTransfer = new IntakeTransferController(hardwareMap);

        shooter.start();
    }

    @Override
    public void loop() {
        double eixoY = -gamepad1.left_stick_y;
        double eixoX = gamepad1.left_stick_x;

        drive.dirigirArcade(eixoY, eixoX);
        if (gamepad1.right_bumper)
            ligarIntakeAndTransfer();
        if  (gamepad1.right_trigger_pressed)
            ligarShooter();
        flor.update(gamepad1);
    }
    @Override
    public void stop(){
        finalizar();
    }

    private void ligarIntakeAndTransfer(){
        intakeTransfer.ligarIntake();
    }
    private void ligarShooter() {
        shooter.update();
    }
    private void finalizar(){
        drive.parar();
        shooter.parar();
        intakeTransfer.parar();
        flor.stop();
    }
}
