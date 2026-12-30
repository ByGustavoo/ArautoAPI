package br.com.arautoapi.controller.dashboard;

import br.com.arautoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class DashboardControllerTest extends AbstractControllerTest {

    @Test
    void buscarDashboardTest() throws Exception {
        var sessao = entrarComo("Helena Prado");

        mockMvc.perform(get("/v1/dashboard?inicio=2026-12-01&fim=2026-12-30").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entradasPorDia.length()").value(30));
        mockMvc.perform(get("/v1/dashboard?inicio=2026-12-01").cookie(sessao)).andExpect(status().isBadRequest());
        mockMvc.perform(get("/v1/dashboard?inicio=2026-12-01&fim=2026-12-30").cookie(entrarComo("Marcos Ribeiro"))).andExpect(status().isForbidden());
    }
}