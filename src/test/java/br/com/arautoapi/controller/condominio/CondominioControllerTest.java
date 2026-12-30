package br.com.arautoapi.controller.condominio;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.condominio.CondominioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class CondominioControllerTest extends AbstractControllerTest {

    @Autowired
    private CondominioRepository condominioRepository;

    @Test
    void buscarCondominioTest() throws Exception {
        mockMvc.perform(get("/v1/condominio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mudanca").value(nullValue()))
                .andExpect(jsonPath("$.cadastro.por").value("Helena Prado"))
                .andExpect(jsonPath("$.nome").value("Residencial Jardim das Acácias"))
                .andExpect(jsonPath("$.cadastro.em").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}")));
    }

    @Test
    void buscarCondominioSemPrepararTest() throws Exception {
        condominioRepository.deleteAll();
        condominioRepository.flush();

        mockMvc.perform(get("/v1/condominio")).andExpect(status().isNoContent());
    }

    @Test
    void atualizarCondominioTest() throws Exception {
        var request = lerRequest("condominio/atualizarCondominioRequest.json");

        enviarPut("/v1/condominio", request, entrarComo("Helena Prado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Residencial das Acácias"))
                .andExpect(jsonPath("$.mudanca.por").value("Helena Prado"));

        enviarPut("/v1/condominio", request, entrarComo("Marcos Ribeiro")).andExpect(status().isForbidden());
    }
}