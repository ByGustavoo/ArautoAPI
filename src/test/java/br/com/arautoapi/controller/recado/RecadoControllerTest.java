package br.com.arautoapi.controller.recado;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.recado.RecadoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RecadoControllerTest extends AbstractControllerTest {

    @Autowired
    private RecadoRepository recadoRepository;

    @Test
    void salvarRecadoTest() throws Exception {
        enviarPost("/v1/recados", lerRequest("recado/salvarRecadoRequest.json"), entrarComo("Marcos Ribeiro"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lido").value(true));
    }

    @Test
    void salvarLeiturasTest() throws Exception {
        var request = lerRequest("recado/salvarLeiturasRequest.json");

        enviarPost("/v1/recados/leituras", request.formatted(emAberto()), entrarComo("Joana Melo")).andExpect(status().isNoContent());
        enviarPost("/v1/recados/leituras", request.formatted(UUID.randomUUID()), entrarComo("Joana Melo"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("O recado não existe mais!"));
    }

    @Test
    void salvarResolucaoTest() throws Exception {
        enviarPost("/v1/recados/" + emAberto() + "/resolucao", "", entrarComo("Marcos Ribeiro"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resolucao.por").value("Marcos Ribeiro"));
    }

    @Test
    void deletarResolucaoTest() throws Exception {
        testDelete("/v1/recados/" + emAberto() + "/resolucao", entrarComo("Marcos Ribeiro"));
    }

    private UUID emAberto() {
        return buscar(recadoRepository, recado -> recado.getResolucao() == null).getId();
    }
}