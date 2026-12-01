package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Configurações fixas do TeleOp Regional Aion.
 *
 * Ajuste aqui as calibrações, nomes do Robot Configuration e posições físicas.
 * Estados que mudam durante a partida ficam nos controladores, não nesta classe.
 */
public final class TeleopRegionalConfig {
    private TeleopRegionalConfig() {
        // Classe utilitária: não instanciar.
    }

    // =============================================================
    // NOMES NO ROBOT CONFIGURATION
    // =============================================================

    public static final String MOTOR_DIREITO = "motorDir";
    public static final String MOTOR_ESQUERDO = "motorEsq";
    public static final String MOTOR_INTAKE = "motorIntake";
    public static final String MOTOR_SHOOTER = "motorShooter";

    public static final String SERVO_ANGULACAO = "servoAngulacao";
    public static final String SERVO_TRAVA = "servoTrava";
    public static final String SERVO_FLOR_1 = "servoElevacao1";
    public static final String SERVO_FLOR_2 = "servoElevacao2";

    // =============================================================
    // DRIVE TRAIN
    // =============================================================

    public static final double DRIVE_POTENCIA_NORMAL = 0.5;
    public static final double DRIVE_POTENCIA_MAXIMA = 1.0;
    public static final double DRIVE_TICKS_POR_VOLTA = 537.6;
    public static final double DRIVE_CIRCUNFERENCIA_RODA_CM = 9.6 * Math.PI;

    // =============================================================
    // SHOOTER V2: PRESETS E VELOCIDADE
    // =============================================================

    public static final double SHOOTER_TICKS_POR_VOLTA = 28.0;
    public static final double SHOOTER_TOLERANCIA_RPM = 50.0;
    public static final long SHOOTER_TEMPO_ESTAVEL_NS = 250_000_000L;

    public static final double SHOOTER_RPM_B = 3365.0;
    public static final double SHOOTER_ANGULO_B_GRAUS = 0.0;
    public static final double SHOOTER_DISTANCIA_B = 110.0;

    public static final double SHOOTER_RPM_X = 3375.0;
    public static final double SHOOTER_ANGULO_X_GRAUS = 135.0;
    public static final double SHOOTER_DISTANCIA_X = 100.0;

    // =============================================================
    // SHOOTER V2: CAPUZ / TRANSMISSÃO / SERVO
    // =============================================================

    public static final double CAPUZ_DENTES_SERVO = 19.0;
    public static final double CAPUZ_DENTES_MECANISMO = 16.0;
    public static final double CAPUZ_RELACAO_ENGRENAGEM =
            CAPUZ_DENTES_SERVO / CAPUZ_DENTES_MECANISMO;
    public static final double CAPUZ_SENTIDO_ENGRENAGEM = 1.0;
    public static final double CAPUZ_ANGULO_ZERO_GRAUS = 10.0;
    public static final double SERVO_ANGULACAO_ZERO_GRAUS = 180.0;
    public static final double SERVO_ANGULACAO_MIN_GRAUS = 0.0;
    public static final double SERVO_ANGULACAO_MAX_GRAUS = 300.0;
    public static final double SERVO_ANGULACAO_POSICAO_MINIMA = 0.1;
    public static final double SERVO_ANGULACAO_POSICAO_MAXIMA = 0.95;

    // Espera estimada; um Servo padrão não confirma posição física real.
    public static final long SERVO_ANGULACAO_TEMPO_ASSENTAMENTO_NS = 500_000_000L;

    // =============================================================
    // SHOOTER V2: TRAVA FÍSICA
    // =============================================================

    // Este é o servo da TRAVA. Não existe servo de Transfer neste robô.
    public static final double SERVO_TRAVA_POSICAO_FECHADA = 0.5;
    public static final double SERVO_TRAVA_POSICAO_ABERTA = 0.0;
    public static final long SERVO_TRAVA_TEMPO_ABERTURA_NS = 300_000_000L;
    // Estimativa para a trava fechar; validar o tempo na montagem real.
    public static final long SERVO_TRAVA_TEMPO_FECHAMENTO_NS = 300_000_000L;

    // =============================================================
    // INTAKE E AVANÇO DO ARTEFATO (um único motor)
    // =============================================================

    // RB solicita coleta; gatilho direito solicita alimentação ao Shooter.
    // A alimentação usa motorIntake após liberação da trava, sem servo separado.
    public static final double INTAKE_POTENCIA = 1.0;
    public static final double ALIMENTACAO_LIMIAR_GATILHO = 0.25;

    // =============================================================
    // MECANISMO DA FLOR (dois servos)
    // =============================================================

    public static final double FLOR_SERVO_1_ELEVADA = 0.6;
    public static final double FLOR_SERVO_2_ELEVADA = 0.1;
    public static final double FLOR_SERVO_1_ABAIXADA = 0.1;
    public static final double FLOR_SERVO_2_ABAIXADA = 0.6;

    // =============================================================
    // SENTIDOS DOS DISPOSITIVOS (conforme os códigos enviados)
    // =============================================================

    public static final DcMotorSimple.Direction DIRECAO_MOTOR_INTAKE =
            DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction DIRECAO_MOTOR_ESQUERDO =
            DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction DIRECAO_MOTOR_SHOOTER =
            DcMotorSimple.Direction.REVERSE;
    public static final Servo.Direction DIRECAO_SERVO_TRAVA =
            Servo.Direction.REVERSE;
}
