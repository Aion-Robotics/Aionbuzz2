package org.firstinspires.ftc.teamcode.Mecanismos.Shooter;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Configuracoes fixas e valores de calibracao do ShooterV2.
 *
 * Ajuste os valores nesta classe; estados de execucao (RPM medido,
 * preset ativo, trava aberta) permanecem no OpMode.
 */
public final class ShooterConfig {

    private ShooterConfig() {
        // Classe utilitaria: nao instanciar.
    }

    // Nomes exatamente como cadastrados em Robot Configuration.
    public static final String HARDWARE_MOTOR_SHOOTER = "motorShooter";
    public static final String HARDWARE_SERVO_ANGULACAO = "servoAngulacao";
    public static final String HARDWARE_SERVO_TRAVA = "servoTrava";

    // Calibracao do encoder/RPM.
    // Confirmar que o encoder lido fornece 28 ticks por volta do eixo usado.
    public static final double TICKS_POR_VOLTA = 28.0;
    public static final double TOLERANCIA_RPM = 50.0;
    public static final double TEMPO_ESTAVEL_SEGUNDOS = 0.25;

    // Preset B.
    public static final double RPM_B = 2850.0;
    public static final double ANGULO_CAPUZ_B_GRAUS = 200.0;
    public static final double DISTANCIA_B = 110.0;

    // Preset X.
    public static final double RPM_X = 3000.0;
    public static final double ANGULO_CAPUZ_X_GRAUS = 170.0;
    public static final double DISTANCIA_X = 100.0;

    // Referencia mecanica do capuz no gabarito.
    // POSICAO_SERVO_NO_ZERO e o comando normalizado ao qual o capuz
    // precisa estar mecanicamente indexado quando estiver no zero/chao.
    public static final double ANGULO_CAPUZ_ZERO_GRAUS = 0.0;
    public static final double POSICAO_SERVO_NO_ZERO = 0.35;

    // Relacao: dentes no eixo/engrenagem do servo divididos pelos dentes
    // na engrenagem do capuz. Confirmar os dentes da montagem real.
    public static final double DENTES_ENGRENAGEM_SERVO = 19.0;
    public static final double DENTES_ENGRENAGEM_CAPUZ = 16.0;
    public static final double RELACAO_SERVO_POR_CAPUZ =
            DENTES_ENGRENAGEM_SERVO / DENTES_ENGRENAGEM_CAPUZ;

    // Curso efetivo em graus associado a toda a faixa normalizada abaixo.
    // 300 graus e uma hipotese herdada; confirmar no modelo do servo.
    public static final double CURSO_SERVO_CONFIGURADO_GRAUS = 300.0;
    public static final double POSICAO_SERVO_MINIMA = 0.15;
    public static final double POSICAO_SERVO_MAXIMA = 0.85;

    // Sentido logico da conversao capuz -> servo, apos configurar
    // SERVO_ANGULACAO_DIRECAO. Validar em teste curto, sem carga.
    public static final double SENTIDO_CAPUZ = 1.0;

    // Direcoes eletricas dos dispositivos.
    public static final DcMotorSimple.Direction MOTOR_SHOOTER_DIRECAO =
            DcMotorSimple.Direction.REVERSE;
    public static final Servo.Direction SERVO_ANGULACAO_DIRECAO =
            Servo.Direction.REVERSE;

    // Trava automatica: abrir quando RPM estabiliza, fechar caso contrario.
    // Setpoints normalizados, de 0.0 a 1.0; confirmar na montagem.
    public static final double POSICAO_TRAVA_FECHADA = 0.0;
    public static final double POSICAO_TRAVA_ABERTA = 0.5;
}
