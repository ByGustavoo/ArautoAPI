package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.unidade.MoradorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class MoradorControllerTest extends AbstractControllerTest {

    @Autowired
    private MoradorRepository moradorRepository;

    @Test
    void salvarMoradorTest() throws Exception {
        var request = lerRequest("unidade/salvarMoradorRequest.json");

        enviarPost("/v1/unidades/b-304/moradores", request, entrarComo("Helena Prado")).andExpect(status().isCreated());
        enviarPost("/v1/unidades/b-304/moradores", request, entrarComo("Helena Prado")).andExpect(status().isConflict());
        enviarPost("/v1/unidades/b-304/moradores", request, entrarComo("Marcos Ribeiro")).andExpect(status().isForbidden());
    }

    @Test
    void atualizarMoradorTest() throws Exception {
        enviarPut("/v1/unidades/b-304/moradores/" + id(), lerRequest("unidade/atualizarMoradorRequest.json"), entrarComo("Helena Prado"))
                .andExpect(status().isOk());
    }

    @Test
    void deletarMoradorTest() throws Exception {
        testDelete("/v1/unidades/b-304/moradores/" + id(), entrarComo("Helena Prado"));
    }

    private UUID id() {
        return buscar(moradorRepository, morador -> morador.getNome().equals("Pedro Dias")).getId();
    }
}