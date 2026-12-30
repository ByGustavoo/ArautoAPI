package br.com.arautoapi.controller.entrada;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class EntradaControllerTest extends AbstractControllerTest {

    @Autowired
    private EntradaRepository entradaRepository;

    @Test
    void buscarEntradasTest() throws Exception {
        var sessao = entrarComo("Marcos Ribeiro");

        mockMvc.perform(get("/v1/entradas?dia=2026-12-30").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dia").value("2026-12-30"));
        mockMvc.perform(get("/v1/entradas?dia=ontem").cookie(sessao)).andExpect(status().isBadRequest());
    }

    @Test
    void salvarEntradaTest() throws Exception {
        var request = lerRequest("entrada/salvarEntradaRequest.json");
        var sessao = entrarComo("Marcos Ribeiro");

        enviarPost("/v1/entradas", request, sessao).andExpect(status().isCreated());
        enviarPost("/v1/entradas", request.replace("ABC1D23", "GHT5031"), sessao)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.erro").doesNotExist())
                .andExpect(jsonPath("$.detail").value("A entrada está bloqueada!"))
                .andExpect(jsonPath("$.bloqueio.bloqueadoPor").value("Helena Prado, síndica"));
    }

    @Test
    void salvarEntradaNegadaTest() throws Exception {
        enviarPost("/v1/entradas/negadas", lerRequest("entrada/salvarEntradaNegadaRequest.json"), entrarComo("Marcos Ribeiro"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.negada").value(true));
    }

    @Test
    void salvarAnulacaoTest() throws Exception {
        var id = buscar(entradaRepository, entrada -> entrada.getNome().equals("Rafael Nogueira")).getId();

        enviarPost("/v1/entradas/" + id + "/anulacao", "", entrarComo("Joana Melo"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Só quem registrou ou o síndico pode anular esta entrada!"));
        enviarPost("/v1/entradas/" + id + "/anulacao", "", entrarComo("Helena Prado"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("ANULADA"));
    }
}