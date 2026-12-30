package br.com.arautoapi.service.consulta;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ComparacaoServiceTest extends AbstractTest {

    @Autowired
    private ComparacaoService comparacaoService;

    @Test
    void placaCombinaTest() {
        Assertions.assertTrue(comparacaoService.placaCombina("GHT-5031", "503"));
        Assertions.assertTrue(comparacaoService.placaCombina("GHT-5031", "ght"));
        Assertions.assertFalse(comparacaoService.placaCombina("GHT-5031", "HT5 9"));
        Assertions.assertFalse(comparacaoService.placaCombina("GHTA031", "hta"));
        Assertions.assertFalse(comparacaoService.placaCombina("GHT-5031", "50"));
        Assertions.assertFalse(comparacaoService.placaCombina(null, "5031"));
    }

    @Test
    void nomeCombinaTest() {
        Assertions.assertTrue(comparacaoService.nomeCombina("Carlos Souza", "car sou"));
        Assertions.assertTrue(comparacaoService.nomeCombina("Ana-Lúcia Sá", "lucia"));
        Assertions.assertFalse(comparacaoService.nomeCombina("Carlos Souza", "arlos"));
        Assertions.assertFalse(comparacaoService.nomeCombina("Carlos Souza", " "));
    }

    @Test
    void nomeParecidoTest() {
        Assertions.assertTrue(comparacaoService.nomeParecido("Carlos Souza", "Carlus Souza"));
        Assertions.assertTrue(comparacaoService.nomeParecido("Carlos Souza", "carls"));
        Assertions.assertFalse(comparacaoService.nomeParecido("Carlos Souza", "karlos"));
        Assertions.assertFalse(comparacaoService.nomeParecido("Caio Souza", "cao"));
        Assertions.assertFalse(comparacaoService.nomeParecido("Carlos Souza", "Carlos Lima"));
    }

    @Test
    void primeiroNomeParecidoTest() {
        Assertions.assertTrue(comparacaoService.primeiroNomeParecido("Carlos Souza", "Carlos Lima"));
        Assertions.assertFalse(comparacaoService.primeiroNomeParecido("João Carlos", "Carlos Lima"));
        Assertions.assertFalse(comparacaoService.primeiroNomeParecido("Carlos Souza", ""));
    }
}