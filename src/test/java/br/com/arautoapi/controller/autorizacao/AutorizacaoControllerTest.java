package br.com.arautoapi.controller.autorizacao;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.autorizacao.AutorizacaoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AutorizacaoControllerTest extends AbstractControllerTest {

    @Autowired
    private AutorizacaoRepository autorizacaoRepository;

    @Test
    void listarAutorizacoesTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");
        enviarPost("/v1/autorizacoes", lerRequest("autorizacao/salvarAutorizacaoRequest.json"), sessao);

        mockMvc.perform(get("/v1/autorizacoes").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entrouEm").value(nullValue()))
                .andExpect(jsonPath("$[0].validade.dias[6]").value(6))
                .andExpect(jsonPath("$[0].validade.dia").doesNotHaveJsonPath())
                .andExpect(jsonPath("$[0].unidade.casa").doesNotHaveJsonPath());
    }

    @Test
    void listarEsperadosTest() throws Exception {
        testGet("/v1/autorizacoes/esperados", entrarComo("Marcos Ribeiro"));
    }

    @Test
    void salvarAutorizacaoTest() throws Exception {
        var request = lerRequest("autorizacao/salvarAutorizacaoRequest.json");

        enviarPost("/v1/autorizacoes", request, entrarComo("Marcos Ribeiro"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registradaPor").value("Marcos Ribeiro"));
        enviarPost("/v1/autorizacoes", request.replace("ABC1D23", "GHT-5031"), entrarComo("Helena Prado"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A placa está bloqueada!"));
    }

    @Test
    void atualizarAutorizacaoTest() throws Exception {
        enviarPut("/v1/autorizacoes/" + id(), lerRequest("autorizacao/atualizarAutorizacaoRequest.json"), entrarComo("Marcos Ribeiro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alteracao.por").value("Marcos Ribeiro"));
    }

    @Test
    void deletarAutorizacaoTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");
        var rota = "/v1/autorizacoes/" + id();

        testDelete(rota, sessao);
        mockMvc.perform(delete(rota).with(csrf()).cookie(sessao)).andExpect(status().isNotFound());
    }

    private UUID id() {
        return buscar(autorizacaoRepository, autorizacao -> autorizacao.getNome().equals("Sônia Batista")).getId();
    }

    @Test
    void buscarPessoaAutorizadaTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        testGet("/v1/autorizacoes/" + id() + "/pessoa", sessao);
        mockMvc.perform(get("/v1/autorizacoes/" + UUID.randomUUID() + "/pessoa").cookie(sessao)).andExpect(status().isNoContent());
    }
}