package br.com.arautoapi.controller.consulta;

import br.com.arautoapi.model.dto.consulta.ConsultaResponse;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
import br.com.arautoapi.service.consulta.ConsultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/consultas")
public class ConsultaController implements ConsultaDocs {

    private final ConsultaService consultaService;

    @Override
    public ResponseEntity<ConsultaResponse> buscarConsulta(String busca) {
        return ResponseEntity.ok(consultaService.consultar(busca));
    }

    @Override
    public ResponseEntity<PessoaConsultadaResponse> buscarPessoa(String nome) {
        return consultaService.buscarPessoa(nome)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}