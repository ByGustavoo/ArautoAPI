package br.com.arautoapi.model.dto.relatorio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record PeriodoDTO(

        LocalDate inicio,

        LocalDate fim

) {
    public PeriodoDTO anterior() {
        return new PeriodoDTO(inicio.minusDays(ChronoUnit.DAYS.between(inicio, fim) + 1), inicio.minusDays(1));
    }
}