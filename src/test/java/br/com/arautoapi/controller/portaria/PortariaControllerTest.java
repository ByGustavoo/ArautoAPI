package br.com.arautoapi.controller.portaria;

import br.com.arautoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PortariaControllerTest extends AbstractControllerTest {

    @Test
    void buscarPainelTest() throws Exception {
        testGet("/v1/portaria/painel", entrarComo("Marcos Ribeiro"));
    }

    @Test
    void buscarResumoTest() throws Exception {
        mockMvc.perform(get("/v1/portaria/resumo").cookie(entrarComo("Marcos Ribeiro")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turnoAtual.porteiro").value("Marcos Ribeiro"));
    }
}