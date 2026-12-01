package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * Controla o Shooter V2 e o servo físico da trava.
 * O avanço do artefato usa motorIntake no OpMode; não há servo de Transfer.
 *
 * Não é um OpMode. O TeleOp principal chama init(), update() e stop().
 */
public class ShooterControler {

    private DcMotorEx motorShooter;
    private Servo servoAngulacao;
    private Servo servoTrava;

    private double rpmAlvo = 0.0;
    private double anguloAlvo = 0.0;
    private double distanciaAlvo = 0.0;
    private String presetAtual = "Desligado";
    private boolean presetSelecionado = false;

    private double velocidadeRealRPM = 0.0;
    private double erroRPM = 0.0;
    private double anguloServoCalculado = Double.NaN;
    private double posicaoServoCalculada = Double.NaN;
    private boolean velocidadeAtingida = false;
    private boolean anguloValido = false;
    private boolean anguloEstabilizado = false;
    private boolean shooterPronto = false;
    private boolean travaAberta = false;
    private boolean alimentacaoSolicitada = false;
    private boolean alimentacaoLiberada = false;
    private String diagnosticoAngulacao = "Aguardando preset";

    private long inicioEstabilidadeNs = 0L;
    private long inicioPosicionamentoAngulacaoNs = 0L;
    private long inicioAberturaTravaNs = 0L;
    private long inicioFechamentoTravaNs = 0L;
    private boolean travaComandadaAberta = false;
    private boolean intakeInibidoPelaTrava = false;

    /** Inicializa o hardware controlado por este componente. */
    public void init(HardwareMap hardwareMap) {
        motorShooter = hardwareMap.get(
                DcMotorEx.class, TeleopRegionalConfig.MOTOR_SHOOTER);
        servoAngulacao = hardwareMap.get(
                Servo.class, TeleopRegionalConfig.SERVO_ANGULACAO);
        servoTrava = hardwareMap.get(
                Servo.class, TeleopRegionalConfig.SERVO_TRAVA);

        motorShooter.setDirection(TeleopRegionalConfig.DIRECAO_MOTOR_SHOOTER);
        motorShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorShooter.setPower(0.0);

        servoTrava.setDirection(TeleopRegionalConfig.DIRECAO_SERVO_TRAVA);
        fecharTrava();
        inicioFechamentoTravaNs = System.nanoTime();
        intakeInibidoPelaTrava = true;
    }

    /**
     * Atualiza Shooter e trava uma vez por ciclo; retorna se o motor Intake
     * pode avançar o artefato neste ciclo.
     * B/X precisam ficar pressionados; X prevalece se ambos estiverem pressionados.
     */
    public boolean update(Gamepad gamepad, Telemetry telemetry) {
        atualizarSelecaoPreset(gamepad);
        controlarVelocidadeShooter();
        controlarAngulacao();

        shooterPronto = presetSelecionado
                && rpmAlvo > 0.0
                && velocidadeAtingida
                && anguloValido
                && anguloEstabilizado;

        boolean podeAlimentar = controlarTravaEAlimentacao(gamepad.right_trigger
                > TeleopRegionalConfig.ALIMENTACAO_LIMIAR_GATILHO);
        adicionarTelemetria(telemetry);
        return podeAlimentar;
    }

    /** Indica que a trava não está confirmadamente fechada para coleta. */
    public boolean isIntakeInhibitedByGate() {
        return intakeInibidoPelaTrava;
    }

    private void atualizarSelecaoPreset(Gamepad gamepad) {
        if (gamepad.x) {
            if (!presetSelecionado || !"X".equals(presetAtual)) {
                selecionarPresetX();
            }
        } else if (gamepad.b) {
            if (!presetSelecionado || !"B".equals(presetAtual)) {
                selecionarPresetB();
            }
        } else {
            desligarShooter();
        }
    }

    private void selecionarPresetB() {
        rpmAlvo = TeleopRegionalConfig.SHOOTER_RPM_B;
        anguloAlvo = TeleopRegionalConfig.SHOOTER_ANGULO_B_GRAUS;
        distanciaAlvo = TeleopRegionalConfig.SHOOTER_DISTANCIA_B;
        iniciarPreset("B");
    }

    private void selecionarPresetX() {
        rpmAlvo = TeleopRegionalConfig.SHOOTER_RPM_X;
        anguloAlvo = TeleopRegionalConfig.SHOOTER_ANGULO_X_GRAUS;
        distanciaAlvo = TeleopRegionalConfig.SHOOTER_DISTANCIA_X;
        iniciarPreset("X");
    }

    private void iniciarPreset(String nome) {
        presetAtual = nome;
        presetSelecionado = true;
        inicioEstabilidadeNs = 0L;
        velocidadeAtingida = false;
        inicioPosicionamentoAngulacaoNs = System.nanoTime();
        anguloEstabilizado = false;
    }

    private void desligarShooter() {
        rpmAlvo = 0.0;
        presetSelecionado = false;
        presetAtual = "Desligado";
        inicioEstabilidadeNs = 0L;
        velocidadeAtingida = false;
        anguloEstabilizado = false;
        shooterPronto = false;
    }

    private void controlarVelocidadeShooter() {
        if (!Double.isFinite(rpmAlvo) || rpmAlvo <= 0.0) {
            motorShooter.setVelocity(0.0);
            motorShooter.setPower(0.0);
            velocidadeRealRPM = 0.0;
            erroRPM = 0.0;
            velocidadeAtingida = false;
            inicioEstabilidadeNs = 0L;
            return;
        }

        motorShooter.setVelocity(rpmParaTicksPorSegundo(rpmAlvo));
        velocidadeRealRPM = ticksPorSegundoParaRPM(
                Math.abs(motorShooter.getVelocity()));
        erroRPM = Math.abs(rpmAlvo - velocidadeRealRPM);

        if (erroRPM <= TeleopRegionalConfig.SHOOTER_TOLERANCIA_RPM) {
            if (inicioEstabilidadeNs == 0L) {
                inicioEstabilidadeNs = System.nanoTime();
            }
            velocidadeAtingida = System.nanoTime() - inicioEstabilidadeNs
                    >= TeleopRegionalConfig.SHOOTER_TEMPO_ESTAVEL_NS;
        } else {
            inicioEstabilidadeNs = 0L;
            velocidadeAtingida = false;
        }
    }

    private double rpmParaTicksPorSegundo(double rpm) {
        return rpm * TeleopRegionalConfig.SHOOTER_TICKS_POR_VOLTA / 60.0;
    }

    private double ticksPorSegundoParaRPM(double ticksPorSegundo) {
        return ticksPorSegundo * 60.0 / TeleopRegionalConfig.SHOOTER_TICKS_POR_VOLTA;
    }

    private void controlarAngulacao() {
        if (!presetSelecionado) {
            anguloValido = false;
            anguloEstabilizado = false;
            anguloServoCalculado = Double.NaN;
            posicaoServoCalculada = Double.NaN;
            diagnosticoAngulacao = "Aguardando B ou X";
            return;
        }

        anguloValido = false;
        anguloServoCalculado = Double.NaN;
        posicaoServoCalculada = Double.NaN;

        if (!Double.isFinite(anguloAlvo)
                || !Double.isFinite(TeleopRegionalConfig.CAPUZ_RELACAO_ENGRENAGEM)
                || TeleopRegionalConfig.CAPUZ_RELACAO_ENGRENAGEM <= 0.0
                || TeleopRegionalConfig.SERVO_ANGULACAO_MAX_GRAUS
                <= TeleopRegionalConfig.SERVO_ANGULACAO_MIN_GRAUS) {
            anguloEstabilizado = false;
            diagnosticoAngulacao = "Configuracao ou alvo angular invalido";
            return;
        }

        double variacaoCapuz = anguloAlvo
                - TeleopRegionalConfig.CAPUZ_ANGULO_ZERO_GRAUS;
        anguloServoCalculado = TeleopRegionalConfig.SERVO_ANGULACAO_ZERO_GRAUS
                + TeleopRegionalConfig.CAPUZ_SENTIDO_ENGRENAGEM
                * variacaoCapuz / TeleopRegionalConfig.CAPUZ_RELACAO_ENGRENAGEM;

        if (!Double.isFinite(anguloServoCalculado)
                || anguloServoCalculado < TeleopRegionalConfig.SERVO_ANGULACAO_MIN_GRAUS
                || anguloServoCalculado > TeleopRegionalConfig.SERVO_ANGULACAO_MAX_GRAUS) {
            anguloEstabilizado = false;
            diagnosticoAngulacao = "Alvo fora dos limites do servo";
            return;
        }

        double proporcao = (anguloServoCalculado
                - TeleopRegionalConfig.SERVO_ANGULACAO_MIN_GRAUS)
                / (TeleopRegionalConfig.SERVO_ANGULACAO_MAX_GRAUS
                - TeleopRegionalConfig.SERVO_ANGULACAO_MIN_GRAUS);
        double posicao = TeleopRegionalConfig.SERVO_ANGULACAO_POSICAO_MINIMA
                + proporcao * (TeleopRegionalConfig.SERVO_ANGULACAO_POSICAO_MAXIMA
                - TeleopRegionalConfig.SERVO_ANGULACAO_POSICAO_MINIMA);

        if (!Double.isFinite(posicao)) {
            anguloEstabilizado = false;
            diagnosticoAngulacao = "Posicao normalizada invalida";
            return;
        }

        posicaoServoCalculada = Range.clip(
                posicao,
                TeleopRegionalConfig.SERVO_ANGULACAO_POSICAO_MINIMA,
                TeleopRegionalConfig.SERVO_ANGULACAO_POSICAO_MAXIMA);
        servoAngulacao.setPosition(posicaoServoCalculada);
        anguloValido = true;

        // Servo padrão não fornece feedback físico: esta é uma espera estimada.
        anguloEstabilizado = inicioPosicionamentoAngulacaoNs != 0L
                && System.nanoTime() - inicioPosicionamentoAngulacaoNs
                >= TeleopRegionalConfig.SERVO_ANGULACAO_TEMPO_ASSENTAMENTO_NS;
        diagnosticoAngulacao = anguloEstabilizado
                ? "Alvo valido; espera estimada concluida"
                : "Aguardando assentamento estimado do servo";
    }

    private boolean controlarTravaEAlimentacao(boolean pedidoDeAlimentacao) {
        alimentacaoSolicitada = pedidoDeAlimentacao;
        boolean podeAbrir = alimentacaoSolicitada && shooterPronto;

        if (podeAbrir) {
            inicioFechamentoTravaNs = 0L;
            intakeInibidoPelaTrava = true;

            // Comanda a abertura uma vez e inicia o tempo de movimento.
            if (!travaComandadaAberta) {
                servoTrava.setPosition(
                        TeleopRegionalConfig.SERVO_TRAVA_POSICAO_ABERTA);
                travaComandadaAberta = true;
                inicioAberturaTravaNs = System.nanoTime();
            }

            travaAberta = true;
            alimentacaoLiberada = System.nanoTime() - inicioAberturaTravaNs
                    >= TeleopRegionalConfig.SERVO_TRAVA_TEMPO_ABERTURA_NS;
            return alimentacaoLiberada;
        }

        // Sem pedido/prontidão: pare alimentação e feche a trava. Mantenha o
        // Intake inibido durante o tempo estimado de retorno à posição fechada.
        alimentacaoLiberada = false;
        inicioAberturaTravaNs = 0L;
        travaAberta = false;
        if (travaComandadaAberta) {
            servoTrava.setPosition(
                    TeleopRegionalConfig.SERVO_TRAVA_POSICAO_FECHADA);
            travaComandadaAberta = false;
            inicioFechamentoTravaNs = System.nanoTime();
        } else {
            servoTrava.setPosition(
                    TeleopRegionalConfig.SERVO_TRAVA_POSICAO_FECHADA);
        }

        if (inicioFechamentoTravaNs != 0L) {
            intakeInibidoPelaTrava = System.nanoTime() - inicioFechamentoTravaNs
                    < TeleopRegionalConfig.SERVO_TRAVA_TEMPO_FECHAMENTO_NS;
            if (!intakeInibidoPelaTrava) {
                inicioFechamentoTravaNs = 0L;
            }
        } else {
            intakeInibidoPelaTrava = false;
        }
        return false;
    }

    private void fecharTrava() {
        servoTrava.setPosition(TeleopRegionalConfig.SERVO_TRAVA_POSICAO_FECHADA);
        travaAberta = false;
        travaComandadaAberta = false;
        intakeInibidoPelaTrava = false;
        inicioAberturaTravaNs = 0L;
        inicioFechamentoTravaNs = 0L;
    }

    private void adicionarTelemetria(Telemetry telemetry) {
        telemetry.addData("Shooter preset", presetAtual);
        telemetry.addData("Shooter RPM alvo", "%.0f", rpmAlvo);
        telemetry.addData("Shooter RPM real", "%.0f", velocidadeRealRPM);
        telemetry.addData("Shooter erro RPM", "%.1f", erroRPM);
        telemetry.addData("Shooter velocidade estabilizada", velocidadeAtingida);
        telemetry.addData("Capuz alvo (graus)", presetSelecionado ? anguloAlvo : "--");
        telemetry.addData("Servo angulacao calculado (graus)", "%.1f", anguloServoCalculado);
        telemetry.addData("Servo angulacao posicao SDK", "%.3f", posicaoServoCalculada);
        telemetry.addData("Capuz angulo valido", anguloValido);
        telemetry.addData("Capuz assentamento estimado", anguloEstabilizado);
        telemetry.addData("Shooter pronto para alimentar", shooterPronto);
        telemetry.addData("Pedido de alimentação (gatilho)", alimentacaoSolicitada);
        telemetry.addData("Alimentação liberada pelo intertravamento", alimentacaoLiberada);
        telemetry.addData("Trava aberta", travaAberta);
        telemetry.addData("Intake inibido pela trava", intakeInibidoPelaTrava);
        telemetry.addData("Diagnostico Shooter", diagnosticoAngulacao);
        telemetry.addData("Distancia preset (referencia)", distanciaAlvo);
    }

    /** Para o Shooter e fecha a trava física. */
    public void stop() {
        if (motorShooter != null) {
            motorShooter.setVelocity(0.0);
            motorShooter.setPower(0.0);
        }
        if (servoTrava != null) {
            fecharTrava();
        }
    }
}