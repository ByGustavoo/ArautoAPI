package br.com.arautoapi.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public final class DataUtil {

    private static final ZoneId FUSO_DO_CONDOMINIO = ZoneId.of("America/Sao_Paulo");

    private DataUtil() {
    }

    public static LocalDateTime noHorarioDoCondominio(OffsetDateTime dataHora) {
        return dataHora == null ? null : dataHora.atZoneSameInstant(FUSO_DO_CONDOMINIO).toLocalDateTime();
    }

    public static LocalDate hoje() {
        return LocalDate.now(FUSO_DO_CONDOMINIO);
    }

    public static int diasEntre(OffsetDateTime inicio, OffsetDateTime fim) {
        return (int) ChronoUnit.DAYS.between(noHorarioDoCondominio(inicio).toLocalDate(), noHorarioDoCondominio(fim).toLocalDate());
    }
}