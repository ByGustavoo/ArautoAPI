package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.config.SessaoFilter;
import br.com.arautoapi.repository.condominio.CondominioRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SessaoControllerTest extends AbstractControllerTest {

    private String salvarSessaoRequest;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CondominioRepository condominioRepository;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarSessaoRequest == null) {
            salvarSessaoRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/sessao/salvarSessaoRequest.json")));
        }
    }

    @Test
    void buscarSessaoTest() throws Exception {
        mockMvc.perform(get("/v1/sessao").cookie(entrarComo("Marcos Ribeiro")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preparado").value(true))
                .andExpect(jsonPath("$.usuario.nome").value("Marcos Ribeiro"))
                .andExpect(jsonPath("$.usuario.turno").value("06h às 18h"));
    }

    @Test
    void buscarSessaoSemEntrarTest() throws Exception {
        mockMvc.perform(get("/v1/sessao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preparado").value(true))
                .andExpect(jsonPath("$.usuario").value(nullValue()));
    }

    @Test
    void buscarSessaoSemPrepararTest() throws Exception {
        condominioRepository.deleteAll();
        condominioRepository.flush();

        mockMvc.perform(get("/v1/sessao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preparado").value(false));
    }

    @Test
    void listarQuemPodeEntrarTest() throws Exception {
        mockMvc.perform(get("/v1/sessao/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].nome").value("Marcos Ribeiro"))
                .andExpect(jsonPath("$[0].ultimoAcesso").doesNotExist());
    }

    @Test
    void salvarSessaoTest() throws Exception {
        var idUsuario = buscar(usuarioRepository, usuario -> usuario.getNome().equals("Helena Prado")).getId();

        enviarPost("/v1/sessao", salvarSessaoRequest.formatted(idUsuario))
                .andExpect(status().isCreated())
                .andExpect(cookie().httpOnly(SessaoFilter.COOKIE, true))
                .andExpect(cookie().sameSite(SessaoFilter.COOKIE, "Strict"))
                .andExpect(jsonPath("$.perfil").value("SINDICO"));
    }

    @Test
    void salvarSessaoSemAcessoTest() throws Exception {
        enviarPost("/v1/sessao", salvarSessaoRequest.formatted(UUID.randomUUID()))
                .andExpect(status().isConflict())
                .andExpect(cookie().doesNotExist(SessaoFilter.COOKIE))
                .andExpect(jsonPath("$.detail").value("Esta pessoa não pode mais entrar!"));
    }

    @Test
    void salvarSessaoSemTokenCsrfTest() throws Exception {
        mockMvc.perform(post("/v1/sessao").contentType(MediaType.APPLICATION_JSON).content(salvarSessaoRequest.formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void deletarSessaoTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        testDelete("/v1/sessao", sessao);

        mockMvc.perform(get("/v1/sessao").cookie(sessao))
                .andExpect(jsonPath("$.usuario").value(nullValue()));
    }
}