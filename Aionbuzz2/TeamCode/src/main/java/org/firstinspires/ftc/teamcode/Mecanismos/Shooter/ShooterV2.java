package org.firstinspires.ftc.teamcode.Mecanismos.Shooter;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Shooter Completo Corrigido", group = "Shooter")
public class ShooterV2 extends OpMode {

    // =====================================================
    // 1. HARDWARE
    // =====================================================

    private DcMotorEx motorShooter;
    private Servo servoAngulacao;
    private Servo servoTrava;

    // =====================================================
    // 2. CALIBRACAO DO MOTOR
    // =====================================================

    // Confirmar no manual/configuracao do motor quantos ticks por volta
    // correspondem ao eixo lido pelo encoder.
    public static final double TICKS_POR_VOLTA = 28.0;
    public static final double TOLERANCIA_RPM = 50.0;
    public static final double TEMPO_ESTAVEL_SEGUNDOS = 0.25;

    // =====================================================
    // 3. PRESETS
    // Mantidos conforme a programacao geral enviada.
    // =====================================================

    public static final double RPM_B = 3365.0;
    public static final double ANGULACAO_B = 0.0;
    public static final double DISTANCIA_B = 110.0;

    public static final double RPM_X = 3375.0;
    public static final double ANGULACAO_X = 135.0;
    public static final double DISTANCIA_X = 100.0;

    public double rpmAlvo = 0.0;
    public double anguloAlvo = 0.0;
    public double distanciaAlvo = 0.0;
    public String presetAtual = "Nenhum";
    public boolean presetSelecionado = false;

    // =====================================================
    // 4. CALIBRACAO DO CAPUZ E DO SERVO
    // Valores de referencia conforme o resumo da versao funcional.
    // =====================================================

    private static final double DENTES_SERVO = 19.0;
    private static final double DENTES_CAPUZ = 16.0;

    // R = dentes do servo / dentes do capuz.
    private static final double RELACAO_ENGRENAGEM =
            DENTES_SERVO / DENTES_CAPUZ;

    // O resumo da versao funcional indica sentido +1,
    // referencia do capuz em 10 graus e do servo em 80 graus.
    private static final double SENTIDO_ENGRENAGEM = 1.0;
    private static final double ANGULO_CAPUZ_ZERO = 10.0;
    private static final double ANGULO_SERVO_ZERO = 180.0;

    // Limites angulares configurados no codigo enviado.
    private static final double ANGULO_SERVO_MINIMO = 0.0;
    private static final double ANGULO_SERVO_MAXIMO = 300.0;

    // Faixa normalizada configurada no codigo enviado; Servo.setPosition
    // recebe valores normalizados entre 0.0 e 1.0.
    private static final double POSICAO_MINIMA = 0.1;
    private static final double POSICAO_MAXIMA = 0.95;

    // =====================================================
    // 5. TRAVA
    // =====================================================

    // Conferir os valores com a montagem real da trava.
    private static final double POSICAO_TRAVA_FECHADA = 0.5;
    private static final double POSICAO_TRAVA_ABERTA = 0;
    private boolean travaAberta = false;

    // =====================================================
    // 6. ESTADO / DIAGNOSTICO
    // =====================================================

    private double velocidadeRealRPM = 0.0;
    private double erroRPM = 0.0;
    private double anguloServoCalculado = Double.NaN;
    private double posicaoServoCalculada = Double.NaN;
    private boolean velocidadeAtingida = false;
    private boolean anguloValido = false;
    private String diagnosticoAngulacao = "Aguardando preset";
    private long inicioEstabilidadeNs = 0L;

    private boolean botaoBAnterior = false;
    private boolean botaoXAnterior = false;
    private boolean botaoAAnterior = false;

    // =====================================================
    // 7. INICIALIZACAO
    // =====================================================

    @Override
    public void init() {
        motorShooter = hardwareMap.get(DcMotorEx.class, "motorShooter");
        servoAngulacao = hardwareMap.get(Servo.class, "servoAngulacao");
        servoTrava = hardwareMap.get(Servo.class, "servoTrava");
        servoTrava.setDirection(Servo.Direction.REVERSE);

        motorShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorShooter.setDirection(DcMotorSimple.Direction.REVERSE);
        motorShooter.setPower(0.0);

        servoTrava.setPosition(POSICAO_TRAVA_FECHADA);

        // O servo do capuz nao e movimentado ate que B ou X seja selecionado.
        telemetry.addLine("Shooter inicializado");
        telemetry.addLine("Trava fechada; selecione B ou X para posicionar o capuz");
        telemetry.update();
    }

    // =====================================================
    // 8. CONVERSOES DE VELOCIDADE
    // DcMotorEx.setVelocity e getVelocity usam ticks por segundo.
    // =====================================================

    private double rpmParaTicksPorSegundo(double rpm) {
        return rpm * TICKS_POR_VOLTA / 60.0;
    }

    private double ticksPorSegundoParaRPM(double ticksPorSegundo) {
        return ticksPorSegundo * 60.0 / TICKS_POR_VOLTA;
    }

    // =====================================================
    // 9. CALCULO E VALIDACAO DO SERVO DO CAPUZ
    // =====================================================

    private boolean calcularPosicaoServo(double anguloCapuz) {
        anguloValido = false;
        anguloServoCalculado = Double.NaN;
        posicaoServoCalculada = Double.NaN;

        if (!Double.isFinite(anguloCapuz)
                || !Double.isFinite(RELACAO_ENGRENAGEM)
                || RELACAO_ENGRENAGEM <= 0.0
                || !Double.isFinite(ANGULO_SERVO_MINIMO)
                || !Double.isFinite(ANGULO_SERVO_MAXIMO)
                || ANGULO_SERVO_MAXIMO <= ANGULO_SERVO_MINIMO
                || !Double.isFinite(POSICAO_MINIMA)
                || !Double.isFinite(POSICAO_MAXIMA)
                || POSICAO_MINIMA < 0.0
                || POSICAO_MAXIMA > 1.0
                || POSICAO_MAXIMA <= POSICAO_MINIMA) {
            diagnosticoAngulacao = "Configuracao ou alvo angular invalido";
            return false;
        }

        double variacaoCapuz = anguloCapuz - ANGULO_CAPUZ_ZERO;
        anguloServoCalculado = ANGULO_SERVO_ZERO
                + SENTIDO_ENGRENAGEM * variacaoCapuz / RELACAO_ENGRENAGEM;

        if (!Double.isFinite(anguloServoCalculado)) {
            diagnosticoAngulacao = "Calculo do angulo do servo nao finito";
            return false;
        }

        if (anguloServoCalculado < ANGULO_SERVO_MINIMO
                || anguloServoCalculado > ANGULO_SERVO_MAXIMO) {
            diagnosticoAngulacao = "Alvo fora dos limites angulares do servo";
            return false;
        }

        double proporcao = (anguloServoCalculado - ANGULO_SERVO_MINIMO)
                / (ANGULO_SERVO_MAXIMO - ANGULO_SERVO_MINIMO);
        double posicao = POSICAO_MINIMA
                + proporcao * (POSICAO_MAXIMA - POSICAO_MINIMA);

        if (!Double.isFinite(posicao)) {
            diagnosticoAngulacao = "Posicao normalizada nao finita";
            return false;
        }

        // A faixa calibrada e preservada; clip evita ultrapassar o intervalo
        // aceito pelo servo se houver pequena imprecisao numerica.
        posicaoServoCalculada = Range.clip(posicao, POSICAO_MINIMA, POSICAO_MAXIMA);
        anguloValido = true;
        diagnosticoAngulacao = "Alvo valido; comando enviado ao servo";
        return true;
    }

    // =====================================================
    // 10. SELECAO DOS PRESETS
    // =====================================================

    private void selecionarPresetB() {
        rpmAlvo = RPM_B;
        anguloAlvo = ANGULACAO_B;
        distanciaAlvo = DISTANCIA_B;
        presetAtual = "B";
        presetSelecionado = true;
    }

    private void selecionarPresetX() {
        rpmAlvo = RPM_X;
        anguloAlvo = ANGULACAO_X;
        distanciaAlvo = DISTANCIA_X;
        presetAtual = "X";
        presetSelecionado = true;
    }

    // =====================================================
    // 11. CONTROLE DO MOTOR
    // =====================================================

    private void controlarShooter() {
        if (!Double.isFinite(rpmAlvo) || rpmAlvo <= 0.0) {
            motorShooter.setVelocity(0.0);
            velocidadeRealRPM = 0.0;
            erroRPM = 0.0;
            velocidadeAtingida = false;
            inicioEstabilidadeNs = 0L;
            return;
        }

        motorShooter.setVelocity(rpmParaTicksPorSegundo(rpmAlvo));

        double ticksReais = motorShooter.getVelocity();
        velocidadeRealRPM = ticksPorSegundoParaRPM(Math.abs(ticksReais));
        erroRPM = Math.abs(rpmAlvo - velocidadeRealRPM);

        if (erroRPM <= TOLERANCIA_RPM) {
            if (inicioEstabilidadeNs == 0L) {
                inicioEstabilidadeNs = System.nanoTime();
            }

            double tempoEstavel = (System.nanoTime() - inicioEstabilidadeNs)
                    / 1_000_000_000.0;
            velocidadeAtingida = tempoEstavel >= TEMPO_ESTAVEL_SEGUNDOS;
        } else {
            inicioEstabilidadeNs = 0L;
            velocidadeAtingida = false;
        }
    }

    // =====================================================
    // 12. CONTROLE DO CAPUZ
    // =====================================================

    private void controlarAngulacao() {
        if (!presetSelecionado) {
            diagnosticoAngulacao = "Aguardando selecao de preset";
            return;
        }

        if (calcularPosicaoServo(anguloAlvo)) {
            servoAngulacao.setPosition(posicaoServoCalculada);
        }
        // Se o alvo for invalido, nao envia um comando novo ao servo:
        // preserva a ultima posicao comandada e informa o motivo na telemetria.
    }

    // =====================================================
    // 13. CONTROLE DA TRAVA
    // =====================================================

    private void controlarTrava() {
        // A trava abre somente enquanto o operador segura RB e a velocidade
        // do shooter permaneceu dentro da tolerancia pelo tempo configurado.
        travaAberta = gamepad1.right_bumper
                && velocidadeAtingida
                && rpmAlvo > 0.0;

        servoTrava.setPosition(travaAberta
                ? POSICAO_TRAVA_ABERTA
                : POSICAO_TRAVA_FECHADA);
    }

    // =====================================================
    // 14. LOOP PRINCIPAL
    // =====================================================

    @Override
    public void loop() {
        boolean bPressionado = gamepad1.b && !botaoBAnterior;
        boolean xPressionado = gamepad1.x && !botaoXAnterior;
        boolean aPressionado = gamepad1.a && !botaoAAnterior;

        // X tem prioridade se B e X forem pressionados no mesmo ciclo.
        if (xPressionado) {
            selecionarPresetX();
        } else if (bPressionado) {
            selecionarPresetB();
        }

        if (aPressionado) {
            rpmAlvo = 0.0;
            presetAtual = "Desligado";
            inicioEstabilidadeNs = 0L;
            velocidadeAtingida = false;
        }

        controlarShooter();
        controlarAngulacao();
        controlarTrava();

        botaoBAnterior = gamepad1.b;
        botaoXAnterior = gamepad1.x;
        botaoAAnterior = gamepad1.a;

        // =================================================
        // TELEMETRIA
        // =================================================

        telemetry.addData("Preset", presetAtual);
        telemetry.addData("RPM desejado", rpmAlvo);
        telemetry.addData("RPM real (estimado pelo encoder)", velocidadeRealRPM);
        telemetry.addData("Erro RPM", erroRPM);
        telemetry.addData("Velocidade estabilizada", velocidadeAtingida);
        telemetry.addData("Angulo alvo do capuz", presetSelecionado ? anguloAlvo : "--");
        telemetry.addData("Angulo calculado do servo", anguloServoCalculado);
        telemetry.addData("Posicao comandada ao servo", posicaoServoCalculada);
        telemetry.addData("Angulacao valida", anguloValido);
        telemetry.addData("Diagnostico angulacao", diagnosticoAngulacao);
        telemetry.addData("Posicao reportada pelo controlador", servoAngulacao.getPosition());
        telemetry.addData("Trava aberta", travaAberta);
        telemetry.addData("Distancia de referencia", distanciaAlvo);
        telemetry.update();
    }

    // =====================================================
    // 15. ENCERRAMENTO
    // =====================================================

    @Override
    public void stop() {
        motorShooter.setVelocity(0.0);
        motorShooter.setPower(0.0);
        servoTrava.setPosition(POSICAO_TRAVA_FECHADA);
    }
}