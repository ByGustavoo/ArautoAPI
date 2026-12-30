package br.com.arautoapi.controller.preparacao;

import br.com.arautoapi.model.dto.preparacao.PreparacaoRequest;
import br.com.arautoapi.model.dto.sessao.SessaoResponse;
import br.com.arautoapi.service.preparacao.PreparacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/preparacao")
public class PreparacaoController implements PreparacaoDocs {

    private final PreparacaoService preparacaoService;

    @Override
    public ResponseEntity<SessaoResponse> salvarPreparacao(PreparacaoRequest preparacaoRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(preparacaoService.salvar(preparacaoRequest));
    }
}