package br.com.arautoapi.service.encomenda;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EncomendaServiceTest extends AbstractTest {

    @Autowired
    private EncomendaService encomendaService;

    @Autowired
    private UnidadeRepository unidadeRepository;

    @Test
    void listarPendentesTest() {
        var encomendas = encomendaService.listarPendentes(unidade("a-306"));

        Assertions.assertEquals(2, encomendas.size());
        Assertions.assertEquals("1306", encomendas.getFirst().ramal());
        Assertions.assertEquals("Jadlog", encomendas.getFirst().transportadora());
        Assertions.assertTrue(encomendas.getFirst().diasParada() >= 9);
        Assertions.assertTrue(encomendas.getFirst().chegada().isBefore(encomendas.getLast().chegada()));
    }

    @Test
    void listarRetiradasTest() {
        var encomendas = encomendaService.listarRetiradas(unidade("a-405"));

        Assertions.assertEquals(1, encomendas.size());
        Assertions.assertEquals(10, encomendas.getFirst().diasParada());
        Assertions.assertEquals("Patrícia Lessa", encomendas.getFirst().retiradaPor());
        Assertions.assertEquals("Marcos Ribeiro", encomendas.getFirst().entreguePor());
    }

    private Unidade unidade(String chave) {
        return unidadeRepository.findByChave(chave).orElseThrow();
    }

    @Test
    void listarTodasPendentesTest() {
        var encomendas = encomendaService.listarPendentes();

        Assertions.assertEquals(14, encomendas.size());
        Assertions.assertEquals("Fernanda Lopes", encomendas.getFirst().destinatario());
    }
}