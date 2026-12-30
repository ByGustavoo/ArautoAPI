package br.com.arautoapi.service.consulta;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import br.com.arautoapi.service.unidade.UnidadeService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

@SpringBootTest
class ContextoConsultaServiceTest extends AbstractTest {

    @Autowired
    private UnidadeService unidadeService;

    @Autowired
    private ContextoConsultaService contextoConsultaService;

    @Test
    void montarTest() {
        var unidades = unidadeService.detalharTodas().values();
        var visitante = new VisitanteDTO("EDSON FALCAO", TipoPessoa.VISITANTE, null, null, null, null);

        var contexto = contextoConsultaService.montar(List.of(visitante), unidades);

        Assertions.assertEquals(4, contexto.bloqueios().size());
        Assertions.assertEquals(unidades.size(), contexto.unidades().size());
        Assertions.assertEquals(Set.of("edson-falcao"), contexto.visitasPorPessoa().keySet());
        Assertions.assertTrue(contexto.visitasPorPessoa().get("edson-falcao").getFirst().negada());
    }
}