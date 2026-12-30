package br.com.arautoapi.service.consulta;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.StatusConsulta;
import br.com.arautoapi.enums.TipoConsultado;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.consulta.ContextoConsultaDTO;
import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest
class PessoaConsultadaServiceTest extends AbstractTest {

    @Autowired
    private PessoaConsultadaService pessoaConsultadaService;

    @Test
    void descreverTest() {
        var contexto = new ContextoConsultaDTO(List.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of());
        var visitante = new VisitanteDTO("Carlos Souza", TipoPessoa.ENTREGADOR, "iFood", null, null, null);

        var pessoa = pessoaConsultadaService.descrever(visitante, contexto);

        Assertions.assertNull(pessoa.destino());
        Assertions.assertTrue(pessoa.visitas().isEmpty());
        Assertions.assertEquals(StatusConsulta.NOVO, pessoa.status());
        Assertions.assertEquals(TipoConsultado.ENTREGADOR, pessoa.tipo());
    }
}