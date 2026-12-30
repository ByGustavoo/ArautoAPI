package br.com.arautoapi.util;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public final class DataUtil {

    private static final ZoneId FUSO_DO_CONDOMINIO = ZoneId.of("America/Sao_Paulo");

    private DataUtil() {
    }

    public static LocalDateTime noHorarioDoCondominio(OffsetDateTime dataHora) {
        return dataHora == null ? null : dataHora.atZoneSameInstant(FUSO_DO_CONDOMINIO).toLocalDateTime();
    }
}