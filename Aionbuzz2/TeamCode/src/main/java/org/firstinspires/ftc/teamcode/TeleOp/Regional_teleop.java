package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * TeleOp oficial do Regional Aion.
 *
 * Responsabilidades deste OpMode:
 * - Controlar o drivetrain com o gamepad 1.
 * - Controlar o único motor Intake, usado para coleta e avanço do artefato.
 * - Delegar Shooter e o servo físico da trava ao ShooterController.
 * - Delegar os dois servos da flor ao FlorController.
 *
 * Gamepad 1 (único controle usado):
 *   Analógico esquerdo = direção e aceleração
 *   LB                 = potência máxima do drivetrain
 *   Y                  = alterna a flor entre elevada e abaixada
 *   B (manter)          = Shooter preset B
 *   X (manter)          = Shooter preset X (prioridade se B e X juntos)
 *   RB                 = coleta com o motor Intake
 *   Gatilho direito     = solicita alimentação pelo Intake, após a trava liberar
 *   A                   = sem função
 */
@TeleOp(name = "TeleOp Regional Aion", group = "Regional")
public class Regional_teleop extends OpMode {

    private DcMotor motorDir;
    private DcMotor motorEsq;
    private DcMotor motorIntake;

    private final ShooterControler shooterController = new ShooterControler();
    private final FlorControler florController = new FlorControler();

    @Override
    public void init() {
        motorDir = hardwareMap.get(
                DcMotor.class, TeleopRegionalConfig.MOTOR_DIREITO);
        motorEsq = hardwareMap.get(
                DcMotor.class, TeleopRegionalConfig.MOTOR_ESQUERDO);
        motorIntake = hardwareMap.get(
                DcMotor.class, TeleopRegionalConfig.MOTOR_INTAKE);

        motorIntake.setDirection(TeleopRegionalConfig.DIRECAO_MOTOR_INTAKE.REVERSE);

        motorEsq.setDirection(TeleopRegionalConfig.DIRECAO_MOTOR_ESQUERDO);

        // Reinicia os encoders e deixa-os acompanhando posição para odometria.
        motorDir.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorEsq.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorDir.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorEsq.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        motorIntake.setPower(0.0);
        shooterController.init(hardwareMap);
        florController.init(hardwareMap);

        telemetry.addLine("TeleOp Regional Aion inicializado");
        telemetry.addLine("Gamepad 1: drivetrain, flor (Y), Shooter (manter B/X), Intake (RB), alimentação (gatilho direito)");
        telemetry.addLine("Gamepad 2 não é usado");
        telemetry.addLine("A sem função; servoTrava é a trava física e fecha até liberar alimentação");
        telemetry.update();
    }

    @Override
    public void loop() {
        controlarDriveTrain();
        florController.update(gamepad1);
        boolean alimentacaoLiberada = shooterController.update(gamepad1, telemetry);
        boolean intakeInibidoPelaTrava = shooterController.isIntakeInhibitedByGate();
        controlarIntake(alimentacaoLiberada, intakeInibidoPelaTrava);

        telemetry.addData("Distancia drivetrain (cm)", "%.1f", getDistanciaAtualCm());
        telemetry.addData("Pedido de coleta (RB)", gamepad1.right_bumper);
        telemetry.addData("Potencia logica Intake", "%.2f", motorIntake.getPower());
        telemetry.addData("Motor Intake", (gamepad1.right_bumper && !intakeInibidoPelaTrava)
                || alimentacaoLiberada
                ? "Ligado (coleta/alimentacao)" : "Desligado");
        telemetry.addData("Servo da trava", "servoTrava; nao existe servo de Transfer");
        telemetry.addData("Flor", florController.isElevated() ? "Elevada" : "Abaixada");
        telemetry.update();
    }

    private void controlarDriveTrain() {
        double limitePotencia = TeleopRegionalConfig.DRIVE_POTENCIA_NORMAL;
        double stickY = gamepad1.left_stick_y;
        double stickX = -gamepad1.left_stick_x;

        if (gamepad1.left_bumper) {
            limitePotencia = TeleopRegionalConfig.DRIVE_POTENCIA_MAXIMA;
        }

        double movimentoEsquerdo = clip(
                stickY - stickX, -limitePotencia, limitePotencia);
        double movimentoDireito = clip(
                stickY + stickX, -limitePotencia, limitePotencia);

        // Mantém a convenção de sinais do DriveTrain original.
        motorDir.setPower(-movimentoDireito);
        motorEsq.setPower(-movimentoEsquerdo);
        motorDir.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motorEsq.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    private double clip(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private void controlarIntake(boolean alimentacaoLiberada,
                                 boolean intakeInibidoPelaTrava) {
        // LB permite coleta somente com a trava confirmadamente parada/fechada.
        // O gatilho direito usa o mesmo motor para alimentar após a abertura.
        boolean intakeSolicitado = gamepad1.right_bumper;
        boolean coletaPermitida = intakeSolicitado && !intakeInibidoPelaTrava;
        boolean motorLigado = coletaPermitida || alimentacaoLiberada;
        motorIntake.setPower(motorLigado
                ? TeleopRegionalConfig.INTAKE_POTENCIA
                : 0.0);
    }

    private double getDistanciaAtualCm() {
        double distanciaDireita = (motorDir.getCurrentPosition()
                / TeleopRegionalConfig.DRIVE_TICKS_POR_VOLTA)
                * TeleopRegionalConfig.DRIVE_CIRCUNFERENCIA_RODA_CM;
        double distanciaEsquerda = (motorEsq.getCurrentPosition()
                / TeleopRegionalConfig.DRIVE_TICKS_POR_VOLTA)
                * TeleopRegionalConfig.DRIVE_CIRCUNFERENCIA_RODA_CM;
        return (distanciaDireita + distanciaEsquerda) / 2.0;
    }

    @Override
    public void stop() {
        if (motorDir != null) motorDir.setPower(0.0);
        if (motorEsq != null) motorEsq.setPower(0.0);
        if (motorIntake != null) motorIntake.setPower(0.0);
        shooterController.stop();
        florController.stop();
    }
}