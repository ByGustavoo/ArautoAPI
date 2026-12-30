package br.com.arautoapi.util;

import br.com.arautoapi.enums.TipoValidade;
import br.com.arautoapi.model.entity.autorizacao.Validade;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

class ValidadeUtilTest {

    private static final LocalDate DOMINGO = LocalDate.of(2027, 1, 3);

    @Test
    void valeEmTest() {
        var umDia = new Validade(TipoValidade.UM_DIA, DOMINGO, null, null, null);
        var periodo = new Validade(TipoValidade.PERIODO, null, DOMINGO, DOMINGO.plusDays(2), null);
        var domingoESabado = new Validade(TipoValidade.DIAS_DA_SEMANA, null, null, null, List.of(0, 6));

        Assertions.assertEquals(List.of(0), listarDiasQueVale(umDia));
        Assertions.assertEquals(List.of(0, 1, 2), listarDiasQueVale(periodo));
        Assertions.assertEquals(List.of(-1, 0, 6), listarDiasQueVale(domingoESabado));
    }

    private List<Integer> listarDiasQueVale(Validade validade) {
        return IntStream.rangeClosed(-1, 6)
                .filter(dia -> ValidadeUtil.valeEm(validade, DOMINGO.plusDays(dia)))
                .boxed()
                .toList();
    }
}