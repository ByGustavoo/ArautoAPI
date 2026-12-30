package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.config.SessaoFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SessaoControllerTest extends AbstractControllerTest {

    private String salvarSenhaRequest;
    private String salvarSessaoRequest;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarSenhaRequest == null) {
            salvarSenhaRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/sessao/salvarSenhaRequest.json")));
        }

        if (salvarSessaoRequest == null) {
            salvarSessaoRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/sessao/salvarSessaoRequest.json")));
        }
    }

    @Test
    void buscarSessaoTest() throws Exception {
        testGet("/v1/sessao", entrarComo("marcos.ribeiro"));
    }

    @Test
    void buscarSessaoSemEntrarTest() throws Exception {
        mockMvc.perform(get("/v1/sessao"))
                .andExpect(status().isNoContent());
    }

    @Test
    void salvarSessaoTest() throws Exception {
        enviarPost("/v1/sessao", salvarSessaoRequest)
                .andExpect(status().isCreated())
                .andExpect(cookie().httpOnly(SessaoFilter.COOKIE, true))
                .andExpect(cookie().sameSite(SessaoFilter.COOKIE, "Strict"))
                .andExpect(jsonPath("$.usuario.perfil").value("SINDICO"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaProvisoria").value(false));
    }

    @Test
    void salvarSessaoComSenhaErradaTest() throws Exception {
        enviarPost("/v1/sessao", salvarSessaoRequest.replace("guarita123", "outra"))
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().doesNotExist(SessaoFilter.COOKIE))
                .andExpect(jsonPath("$.detail").value("Usuário ou senha incorretos!"));
    }

    @Test
    void salvarSessaoComMuitosErrosTest() throws Exception {
        var senhaErrada = salvarSessaoRequest.replace("guarita123", "outra");

        for (var erro = 1; erro <= 4; erro++) {
            enviarPost("/v1/sessao", senhaErrada).andExpect(status().isUnauthorized());
        }

        enviarPost("/v1/sessao", senhaErrada)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER));

        enviarPost("/v1/sessao", salvarSessaoRequest)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER));
    }

    @Test
    void salvarSessaoSemTokenCsrfTest() throws Exception {
        mockMvc.perform(post("/v1/sessao").contentType(MediaType.APPLICATION_JSON).content(salvarSessaoRequest))
                .andExpect(status().isForbidden());
    }

    @Test
    void salvarSenhaTest() throws Exception {
        enviarPost("/v1/sessao/senha", salvarSenhaRequest)
                .andExpect(status().isCreated())
                .andExpect(cookie().exists(SessaoFilter.COOKIE));

        enviarPost("/v1/sessao/senha", salvarSenhaRequest)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletarSessaoTest() throws Exception {
        var sessao = entrarComo("marcos.ribeiro");

        testDelete("/v1/sessao", sessao);

        mockMvc.perform(get("/v1/sessao").cookie(sessao))
                .andExpect(status().isNoContent());
    }
}