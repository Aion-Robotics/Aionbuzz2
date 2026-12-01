package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;
@TeleOp(name = "ArcadeDrive")
public class DriveTrain extends OpMode {
    DcMotor motorDir, motorEsq, motorIntake;
    public static final double POTENCIA_MAXIMA = 0.5; // 5%
    public static final double TICKS_POR_VOLTA = 537.6;
    public static final double CIRCUNFERENCIA_RODA = 9.6 * Math.PI;

    @Override
    public void init(){
        initHardware();
        telemetry.addData("Status do Hardware", "Registrado");
    }

    @Override
    public void loop(){
        // Odometria
        double totalDistance = getDistanciaAtual();
        telemetry.addData("Distância", "%.1f cm", totalDistance);

        dirigirRobo();
        controlarIntake();
    }

    private void initHardware(){
        // Registra os motores do Drive Train
        motorDir = hardwareMap.get(DcMotor.class, "motorDir");
        motorEsq = hardwareMap.get(DcMotor.class, "motorEsq");
        motorIntake = hardwareMap.get(DcMotor.class, "motorIntake");

        // Reverte o sentido de um dos motores da base e do servo
        motorDir.setDirection(DcMotor.Direction.REVERSE);

        travarMotores();
        resetEncoders();
    }
    private double getDistanciaAtual() {
        int ticksDir = motorDir.getCurrentPosition();
        int ticksEsq = motorEsq.getCurrentPosition();

        double ticksPercorridos = (ticksDir + ticksEsq) / 2.0;
        double distancia = (ticksPercorridos / TICKS_POR_VOLTA) * CIRCUNFERENCIA_RODA;
        return Math.round(distancia);
    }
    private void dirigirRobo(){
        double currentMax = POTENCIA_MAXIMA;

        // Recebe os valores dos analógicos do controle
        double stickY = -gamepad1.left_stick_y;
        double stickX = gamepad1.left_stick_x;

        // Se o botão LB é pressionado, os motores funcionam na capacidade máxima
        if (gamepad1.left_bumper)
            currentMax = 1.0;

        // Guarda as potências individuais de cada motor
        double leftMove = Range.clip(stickY - stickX, -currentMax, currentMax);
        double rightMove = Range.clip(stickY + stickX, -currentMax, currentMax);

        motorDir.setPower(rightMove);
        motorEsq.setPower(leftMove);
    }
    private void controlarIntake(){
        boolean intakeAndTransfer = gamepad1.right_bumper;

        double power = intakeAndTransfer ? 1.0 : 0.0;

        motorIntake.setPower(power);

        telemetry.addData("Status do Coletor",
                intakeAndTransfer ? "Funcionando" : "Parado");
    }
    private void travarMotores(){
        motorDir.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorEsq.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
    private void resetEncoders(){
        // Reseta os ticks na inicialização
        motorDir.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorEsq.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        motorDir.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorEsq.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
}