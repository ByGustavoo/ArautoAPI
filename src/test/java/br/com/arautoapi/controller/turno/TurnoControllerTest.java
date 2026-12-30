package br.com.arautoapi.controller.turno;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.config.SessaoCookie;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class TurnoControllerTest extends AbstractControllerTest {

    @Test
    void buscarTurnoAtualTest() throws Exception {
        mockMvc.perform(get("/v1/turnos/atual").cookie(entrarComo("Marcos Ribeiro")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turno.porteiro").value("Marcos Ribeiro"));
    }

    @Test
    void salvarTurnoTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");
        var request = lerRequest("turno/salvarTurnoRequest.json").formatted(logado("Joana Melo").id());

        enviarPost("/v1/turnos", request, entrarComo("Helena Prado"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Só quem está na portaria pode passar o turno!"));

        var nova = enviarPost("/v1/turnos", request, sessao)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Joana Melo"))
                .andExpect(cookie().httpOnly(SessaoCookie.NOME, true))
                .andReturn()
                .getResponse()
                .getCookie(SessaoCookie.NOME);

        testGet("/v1/turnos/atual", nova);
        mockMvc.perform(get("/v1/turnos/atual").cookie(sessao)).andExpect(status().isUnauthorized());
    }
}