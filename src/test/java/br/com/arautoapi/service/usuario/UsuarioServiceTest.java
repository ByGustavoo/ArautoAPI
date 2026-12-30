package br.com.arautoapi.service.usuario;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class UsuarioServiceTest extends AbstractTest {

    @Autowired
    private UsuarioService usuarioService;

    @Test
    void listarQuemPodeEntrarTest() {
        var nomes = usuarioService.listarQuemPodeEntrar().stream().map(QuemPodeEntrarResponse::nome).toList();

        Assertions.assertEquals(List.of("Marcos Ribeiro", "Joana Melo", "Antônio Farias", "Helena Prado", "Bruno Teles"), nomes);
    }
}