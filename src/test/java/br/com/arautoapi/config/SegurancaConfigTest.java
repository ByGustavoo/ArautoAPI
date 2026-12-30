package br.com.arautoapi.config;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SegurancaConfigTest extends AbstractControllerTest {

    private static final List<String> SO_DO_SINDICO = List.of("/v1/acoes", "/v1/usuarios", "/v1/dashboard", "/v1/relatorios");

    @Test
    void semSessaoTest() throws Exception {
        for (var rota : SO_DO_SINDICO) {
            mockMvc.perform(get(rota))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Entre no sistema para continuar!"));
        }

        mockMvc.perform(get("/v1/entradas")).andExpect(status().isUnauthorized());
    }

    @Test
    void porteiroTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        for (var rota : SO_DO_SINDICO) {
            mockMvc.perform(get(rota).cookie(sessao))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.detail").value("Você não tem permissão para fazer isso!"));
        }

        mockMvc.perform(get("/v1/rota-que-nao-existe").cookie(sessao)).andExpect(status().isNotFound());
    }

    @Test
    void sindicoTest() throws Exception {
        var sessao = entrarComo("Helena Prado");

        for (var rota : SO_DO_SINDICO) {
            mockMvc.perform(get(rota).cookie(sessao)).andExpect(resultado -> Assertions.assertNotEquals(403, resultado.getResponse().getStatus()));
        }
    }

    @Test
    void redeTest() throws Exception {
        mockMvc.perform(get("/v1/sessao").with(vindoDe("192.168.0.20")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Este computador não pode abrir o sistema!"));

        mockMvc.perform(get("/v1/sessao").header("X-Forwarded-For", "127.0.0.1").with(vindoDe("192.168.0.20")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/v1/sessao").with(vindoDe("0:0:0:0:0:0:0:1"))).andExpect(status().isOk());
    }

    private RequestPostProcessor vindoDe(String endereco) {
        return request -> {
            request.setRemoteAddr(endereco);
            return request;
        };
    }
}