package br.com.arautoapi.controller.bloqueio;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.bloqueio.BloqueioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class BloqueioControllerTest extends AbstractControllerTest {

    @Autowired
    private BloqueioRepository bloqueioRepository;

    @Test
    void listarBloqueiosTest() throws Exception {
        testGet("/v1/bloqueios", entrarComo("Marcos Ribeiro"));
    }

    @Test
    void salvarBloqueioTest() throws Exception {
        var request = lerRequest("bloqueio/salvarBloqueioRequest.json");

        enviarPost("/v1/bloqueios", request, entrarComo("Helena Prado")).andExpect(status().isCreated());
        enviarPost("/v1/bloqueios", request, entrarComo("Helena Prado")).andExpect(status().isConflict());
        enviarPost("/v1/bloqueios", request, entrarComo("Marcos Ribeiro")).andExpect(status().isForbidden());
    }

    @Test
    void salvarDesbloqueioTest() throws Exception {
        var request = lerRequest("bloqueio/salvarDesbloqueioRequest.json");
        var rota = "/v1/bloqueios/" + buscar(bloqueioRepository, bloqueio -> "Edson Falcão".equals(bloqueio.getNome())).getId() + "/desbloqueio";

        enviarPost(rota, request, entrarComo("Marcos Ribeiro")).andExpect(status().isForbidden());
        enviarPost(rota, request, entrarComo("Helena Prado")).andExpect(status().isNoContent());
        enviarPost(rota, request, entrarComo("Helena Prado")).andExpect(status().isNotFound());
    }
}