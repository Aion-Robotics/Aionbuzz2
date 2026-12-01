package org.firstinspires.ftc.teamcode.Mecanismos.MechanismsDraft.TeleOp;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Controle completo do mecanismo da flor: configuração, inicialização e lógica.
 *
 * <p>O construtor obtém os dois servos diretamente do HardwareMap e aplica
 * a posição inicial abaixada. Chame {@link #update(Gamepad)} uma vez por
 * ciclo do OpMode.</p>
 */
public final class FlorSubsystem {

    // Padrões conforme cadastrados no Robot Configuration deste robô.
    private static final String SERVO_FLOR_1_PADRAO = "servoElevacao1";
    private static final String SERVO_FLOR_2_PADRAO = "servoElevacao2";

    // Posições padrão calibradas para este robô.
    private static final double FLOR_SERVO_1_ELEVADA_PADRAO = 0.8;
    private static final double FLOR_SERVO_2_ELEVADA_PADRAO = 0.2;
    private static final double FLOR_SERVO_1_ABAIXADA_PADRAO = 0.2;
    private static final double FLOR_SERVO_2_ABAIXADA_PADRAO = 0.8;

    private final Servo servoElevacao1;
    private final Servo servoElevacao2;
    private final double servo1Elevada;
    private final double servo2Elevada;
    private final double servo1Abaixada;
    private final double servo2Abaixada;

    private boolean mecanismoElevado;
    private boolean botaoYAnterior;

    /** Inicializa usando nomes e posições no padrão definido nesta classe. */
    public FlorSubsystem(HardwareMap hardwareMap) {
        this(
                hardwareMap,
                SERVO_FLOR_1_PADRAO,
                SERVO_FLOR_2_PADRAO,
                FLOR_SERVO_1_ELEVADA_PADRAO,
                FLOR_SERVO_2_ELEVADA_PADRAO,
                FLOR_SERVO_1_ABAIXADA_PADRAO,
                FLOR_SERVO_2_ABAIXADA_PADRAO);
    }

    /**
     * Inicializa usando nomes e posições definidos pelo chamador.
     * As posições dos servos devem estar no intervalo [0.0, 1.0].
     */
    public FlorSubsystem(
            HardwareMap hardwareMap,
            String servo1Name,
            String servo2Name,
            double servo1Elevada,
            double servo2Elevada,
            double servo1Abaixada,
            double servo2Abaixada) {
        if (hardwareMap == null) {
            throw new IllegalArgumentException("hardwareMap não pode ser null");
        }
        exigirNome(servo1Name, "servo1Name");
        exigirNome(servo2Name, "servo2Name");
        this.servo1Elevada = exigirPosicao(servo1Elevada, "servo1Elevada");
        this.servo2Elevada = exigirPosicao(servo2Elevada, "servo2Elevada");
        this.servo1Abaixada = exigirPosicao(servo1Abaixada, "servo1Abaixada");
        this.servo2Abaixada = exigirPosicao(servo2Abaixada, "servo2Abaixada");

        servoElevacao1 = hardwareMap.get(Servo.class, servo1Name);
        servoElevacao2 = hardwareMap.get(Servo.class, servo2Name);
        mecanismoElevado = false;
        botaoYAnterior = false;
        aplicarPosicaoAtual();
    }

    /** Alterna a flor entre elevada e abaixada ao pressionar Y. */
    public void update(Gamepad gamepad) {
        if (gamepad == null) {
            throw new IllegalArgumentException("gamepad não pode ser null");
        }

        boolean yAtual = gamepad.y;
        if (yAtual && !botaoYAnterior) {
            mecanismoElevado = !mecanismoElevado;
            aplicarPosicaoAtual();
        }
        botaoYAnterior = yAtual;
    }

    /** Informa o estado lógico atual do mecanismo. */
    public boolean isElevated() {
        return mecanismoElevado;
    }

    /** Retorna a flor à posição segura abaixada. */
    public void stop() {
        mecanismoElevado = false;
        aplicarPosicaoAtual();
    }

    private void aplicarPosicaoAtual() {
        if (mecanismoElevado) {
            servoElevacao1.setPosition(servo1Elevada);
            servoElevacao2.setPosition(servo2Elevada);
        } else {
            servoElevacao1.setPosition(servo1Abaixada);
            servoElevacao2.setPosition(servo2Abaixada);
        }
    }

    private static void exigirNome(String nome, String campo) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser vazio");
        }
    }

    private static double exigirPosicao(double posicao, String campo) {
        if (Double.isNaN(posicao) || Double.isInfinite(posicao)
                || posicao < 0.0 || posicao > 1.0) {
            throw new IllegalArgumentException(campo + " deve estar entre 0.0 e 1.0");
        }
        return posicao;
    }
}