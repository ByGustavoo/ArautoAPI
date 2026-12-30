package br.com.arautoapi.service.unidade;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.MoradorRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class VinculoUnidadeServiceTest extends AbstractTest {

    @Autowired
    private MoradorService moradorService;

    @Autowired
    private UnidadeService unidadeService;

    @Autowired
    private VinculoUnidadeService vinculoUnidadeService;

    @Test
    void podeExcluirTest() {
        var helena = logado("Helena Prado");
        unidadeService.salvar(new UnidadeRequest(new EnderecoUnidadeRequest(null, null, "50"), "4050", List.of(), null), helena);
        Assertions.assertTrue(vinculoUnidadeService.podeExcluir(unidadeService.buscar("casa-50")));

        moradorService.salvar("casa-50", new MoradorRequest("Paulo Nunes", null, true), helena);
        Assertions.assertFalse(vinculoUnidadeService.podeExcluir(unidadeService.buscar("casa-50")));
    }
}