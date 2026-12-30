package br.com.arautoapi.config;

import br.com.arautoapi.model.dto.sessao.SessaoRequest;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.sessao.SessaoService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(value = TestDataBaseConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class AbstractControllerTest extends AbstractTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private SessaoService sessaoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    protected Cookie entrarComo(String nome) {
        var usuario = buscar(usuarioRepository, candidato -> candidato.getNome().equals(nome));
        return new Cookie(SessaoFilter.COOKIE, sessaoService.salvar(new SessaoRequest(usuario.getId())).token());
    }

    protected void testGet(String url, Cookie sessao) throws Exception {
        mockMvc.perform(get(url).cookie(sessao))
                .andExpect(status().isOk());
    }

    protected ResultActions enviarPost(String url, String requestBody) throws Exception {
        return mockMvc.perform(post(url)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
    }

    protected void testDelete(String url, Cookie sessao) throws Exception {
        mockMvc.perform(delete(url).with(csrf()).cookie(sessao))
                .andExpect(status().isNoContent());
    }
}