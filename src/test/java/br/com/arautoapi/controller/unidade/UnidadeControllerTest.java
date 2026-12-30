package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class UnidadeControllerTest extends AbstractControllerTest {

    @Test
    void listarUnidadesTest() throws Exception {
        mockMvc.perform(get("/v1/unidades").cookie(entrarComo("Marcos Ribeiro")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].unidade.bloco").value("A"))
                .andExpect(jsonPath("$[0].unidade.casa").doesNotHaveJsonPath())
                .andExpect(jsonPath("$[137].unidade.casa").value("12"))
                .andExpect(jsonPath("$[137].unidade.bloco").doesNotHaveJsonPath());
    }

    @Test
    void buscarUnidadeTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        mockMvc.perform(get("/v1/unidades/b-304").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podeExcluir").value(false))
                .andExpect(jsonPath("$.entradas[0].motivo").value(nullValue()))
                .andExpect(jsonPath("$.unidade.moradores[0].nome").value("Renata Dias"));

        mockMvc.perform(get("/v1/unidades/z-1").cookie(sessao))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("A unidade não existe mais!"));
    }

    @Test
    void salvarUnidadeTest() throws Exception {
        var request = lerRequest("unidade/salvarUnidadeRequest.json");

        enviarPost("/v1/unidades", request, entrarComo("Helena Prado")).andExpect(status().isCreated());
        enviarPost("/v1/unidades", request, entrarComo("Helena Prado"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A unidade já existe!"));
        enviarPost("/v1/unidades", request, entrarComo("Marcos Ribeiro")).andExpect(status().isForbidden());
    }

    @Test
    void atualizarUnidadeTest() throws Exception {
        enviarPut("/v1/unidades/b-304", lerRequest("unidade/atualizarUnidadeRequest.json"), entrarComo("Helena Prado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ramal").value("5999"));
    }

    @Test
    void deletarUnidadeTest() throws Exception {
        var sessao = entrarComo("Helena Prado");
        enviarPost("/v1/unidades", lerRequest("unidade/salvarUnidadeRequest.json").replaceAll("\\{\\s*\"nome\"[^}]*}", "null"), sessao)
                .andExpect(status().isCreated());

        testDelete("/v1/unidades/d-305", sessao);
    }
}