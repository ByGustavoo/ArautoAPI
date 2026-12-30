package br.com.arautoapi.controller.consulta;

import br.com.arautoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ConsultaControllerTest extends AbstractControllerTest {

    @Test
    void buscarConsultaTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        mockMvc.perform(get("/v1/consultas").param("busca", "edson falcão").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encontrou").value(true))
                .andExpect(jsonPath("$.pessoas[0].status").value("BLOQUEADO"));
        mockMvc.perform(get("/v1/consultas").cookie(sessao))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Informe 'busca' no endereço!"));
    }

    @Test
    void buscarPessoaTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        mockMvc.perform(get("/v1/consultas/pessoa").param("nome", "Edson Falcão").cookie(sessao)).andExpect(status().isOk());
        mockMvc.perform(get("/v1/consultas/pessoa").param("nome", "Ninguém").cookie(sessao)).andExpect(status().isNoContent());
    }
}