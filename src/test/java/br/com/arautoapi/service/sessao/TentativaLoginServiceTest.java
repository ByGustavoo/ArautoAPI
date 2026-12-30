package br.com.arautoapi.service.sessao;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.MuitasTentativasException;
import br.com.arautoapi.repository.sessao.TentativaLoginRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;

@SpringBootTest
class TentativaLoginServiceTest extends AbstractTest {

    @Autowired
    private TentativaLoginService tentativaLoginService;

    @Autowired
    private TentativaLoginRepository tentativaLoginRepository;

    @Test
    void validarEsperaTest() {
        bloquear();

        var erro = Assertions.assertThrows(MuitasTentativasException.class, () -> tentativaLoginService.validarEspera("joana.melo"));
        Assertions.assertEquals("Muitas tentativas. Tente de novo em 5 minutos!", erro.getMessage());
        Assertions.assertEquals(5, erro.getEspera().plusSeconds(59).toMinutes());
        Assertions.assertDoesNotThrow(() -> tentativaLoginService.validarEspera("marcos.ribeiro"));
    }

    @Test
    void validarEsperaTerminadaTest() {
        bloquear();
        tentativaLoginRepository.findById("joana.melo").orElseThrow().setBloqueadoAte(OffsetDateTime.now().minusSeconds(1));

        Assertions.assertDoesNotThrow(() -> tentativaLoginService.validarEspera("joana.melo"));
        Assertions.assertDoesNotThrow(() -> tentativaLoginService.salvarErro("joana.melo"));
        Assertions.assertEquals(1, tentativaLoginRepository.findById("joana.melo").orElseThrow().getErros());
    }

    @Test
    void salvarErroTest() {
        Assertions.assertDoesNotThrow(() -> tentativaLoginService.salvarErro("joana.melo"));
    }

    @Test
    void deletarTest() {
        tentativaLoginService.salvarErro("joana.melo");

        Assertions.assertDoesNotThrow(() -> tentativaLoginService.deletar("joana.melo"));
        Assertions.assertTrue(tentativaLoginRepository.findById("joana.melo").isEmpty());
    }

    @Test
    void deletarAntigasTest() {
        Assertions.assertDoesNotThrow(() -> tentativaLoginService.deletarAntigas());
    }

    private void bloquear() {
        for (var erro = 1; erro <= 4; erro++) {
            tentativaLoginService.salvarErro("joana.melo");
        }

        Assertions.assertThrows(MuitasTentativasException.class, () -> tentativaLoginService.salvarErro("joana.melo"));
    }
}