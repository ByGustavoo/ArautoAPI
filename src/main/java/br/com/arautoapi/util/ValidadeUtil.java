package br.com.arautoapi.util;

import br.com.arautoapi.model.entity.autorizacao.Validade;

import java.time.LocalDate;

public final class ValidadeUtil {

    private ValidadeUtil() {
    }

    public static boolean valeEm(Validade validade, LocalDate dia) {
        return switch (validade.getTipo()) {
            case UM_DIA -> validade.getDia().equals(dia);
            case DIAS_DA_SEMANA -> validade.getDias().contains(dia.getDayOfWeek().getValue() % 7);
            case PERIODO -> !dia.isBefore(validade.getInicio()) && !dia.isAfter(validade.getFim());
        };
    }
}