package br.com.arautoapi.controller.relatorio;

import br.com.arautoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RelatorioControllerTest extends AbstractControllerTest {

    @Test
    void buscarRelatorioTest() throws Exception {
        var sessao = entrarComo("Helena Prado");

        mockMvc.perform(get("/v1/relatorios?inicio=2026-12-01&fim=2026-12-30").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entradasPorDia.length()").value(30));
        mockMvc.perform(get("/v1/relatorios?inicio=2026-12-01").cookie(sessao)).andExpect(status().isBadRequest());
        mockMvc.perform(get("/v1/relatorios?inicio=2026-12-01&fim=2026-12-30").cookie(entrarComo("Marcos Ribeiro"))).andExpect(status().isForbidden());
    }
}