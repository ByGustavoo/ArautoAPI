package br.com.arautoapi.controller.usuario;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class UsuarioControllerTest extends AbstractControllerTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void listarUsuariosTest() throws Exception {
        mockMvc.perform(get("/v1/usuarios").cookie(entrarComo("Helena Prado")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarios[0].nome").value("Helena Prado"))
                .andExpect(jsonPath("$.usuarios[0].cadastro.por").value(nullValue()))
                .andExpect(jsonPath("$.usuarios[5].desativacao.por").value("Helena Prado"))
                .andExpect(jsonPath("$.turnoAtual.porteiro").value("Marcos Ribeiro"));
    }

    @Test
    void salvarUsuarioTest() throws Exception {
        var sessao = entrarComo("Helena Prado");
        var request = lerRequest("usuario/salvarUsuarioRequest.json");

        enviarPost("/v1/usuarios", request, sessao)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.cargo").value("Porteiro"))
                .andExpect(jsonPath("$.cadastro.por").value("Helena Prado"));

        enviarPost("/v1/usuarios", request.replace("Lia Campos", "LIA CÂMPOS"), sessao)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe alguém com este nome!"));
    }

    @Test
    void salvarDesativacaoTest() throws Exception {
        var sessao = entrarComo("Helena Prado");

        enviarPost("/v1/usuarios/" + id("Joana Melo") + "/desativacao", "", sessao).andExpect(status().isNoContent());
        enviarPost("/v1/usuarios/" + id("Joana Melo") + "/desativacao", "", sessao).andExpect(status().isConflict());
        enviarPost("/v1/usuarios/" + id("Helena Prado") + "/desativacao", "", sessao).andExpect(status().isUnprocessableContent());
        enviarPost("/v1/usuarios/" + UUID.randomUUID() + "/desativacao", "", sessao).andExpect(status().isNotFound());
    }

    @Test
    void atualizarUsuarioTest() throws Exception {
        enviarPut("/v1/usuarios/" + id("Joana Melo"), lerRequest("usuario/atualizarUsuarioRequest.json"), entrarComo("Helena Prado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cargo").value("Síndica"))
                .andExpect(jsonPath("$.nome").value("Joana Melo Dias"));
    }

    @Test
    void deletarDesativacaoTest() throws Exception {
        testDelete("/v1/usuarios/" + id("Otto Lins") + "/desativacao", entrarComo("Helena Prado"));
    }

    private UUID id(String nome) {
        return buscar(usuarioRepository, usuario -> usuario.getNome().equals(nome)).getId();
    }
}