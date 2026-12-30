package br.com.arautoapi.controller.encomenda;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class EncomendaControllerTest extends AbstractControllerTest {

    @Autowired
    private EncomendaRepository encomendaRepository;

    @Test
    void listarEncomendasTest() throws Exception {
        testGet("/v1/encomendas", entrarComo("Marcos Ribeiro"));
    }

    @Test
    void salvarEncomendaTest() throws Exception {
        var request = lerRequest("encomenda/salvarEncomendaRequest.json");

        enviarPost("/v1/encomendas", request, entrarComo("Marcos Ribeiro"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.volumes").value(2));
        enviarPost("/v1/encomendas", request.replace("08", "99"), entrarComo("Marcos Ribeiro")).andExpect(status().isNotFound());
    }

    @Test
    void salvarRetiradaTest() throws Exception {
        var request = lerRequest("encomenda/salvarRetiradaRequest.json");
        var rota = "/v1/encomendas/" + buscar(encomendaRepository, encomenda -> encomenda.getRetiradaEm() == null).getId() + "/retirada";

        enviarPost(rota, request, entrarComo("Marcos Ribeiro")).andExpect(status().isCreated());
        enviarPost(rota, request, entrarComo("Marcos Ribeiro"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A encomenda não está mais pendente!"));
    }
}