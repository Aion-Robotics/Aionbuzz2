package org.firstinspires.ftc.teamcode.Mecanismos.MechanismsDraft.Autonomous;

import com.qualcomm.ftccommon.configuration.EditLynxModuleActivity;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Repository.GyroController;

public class AutonomoOpMode2  extends OpMode {
    public enum Etapas {
        ALINHAR_FLOR,
        IR_FLOR,
        DAR_RE,
        PRIMEIRO_GIRO,
        IR_HIVE,
        SEGUNDO_GIRO,
        APROXIMAR_HIVE,
        ALINHAR_HIVE
    }
    private Etapas etapa;
    private ElapsedTime timer = new ElapsedTime();
    GyroController gyro;


    @Override
    public void init() {
        gyro = new GyroController(hardwareMap);
        mudarEtapa(Etapas.ALINHAR_FLOR);
    }

    @Override
    public void loop() {
        switch (etapa){
            case ALINHAR_FLOR:
                gyro.updateTurn();
            case IR_FLOR:

        }


    }
    private void mudarEtapa(Etapas novaEtapa){
        etapa = novaEtapa;
        timer.reset();
    }
}
