package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.SessaoCookie;
import br.com.arautoapi.model.dto.sessao.SessaoRequest;
import br.com.arautoapi.model.dto.sessao.SessaoResponse;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.service.preparacao.PreparacaoService;
import br.com.arautoapi.service.sessao.SessaoService;
import br.com.arautoapi.service.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/sessao")
public class SessaoController implements SessaoDocs {

    private final SessaoCookie sessaoCookie;
    private final SessaoService sessaoService;
    private final UsuarioMapper usuarioMapper;
    private final UsuarioService usuarioService;
    private final PreparacaoService preparacaoService;

    @Override
    public ResponseEntity<SessaoResponse> buscarSessao(UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(new SessaoResponse(preparacaoService.foiPreparado(), usuarioMapper.toResponse(usuarioDTO)));
    }

    @Override
    public ResponseEntity<List<QuemPodeEntrarResponse>> listarQuemPodeEntrar() {
        return ResponseEntity.ok(usuarioService.listarQuemPodeEntrar());
    }

    @Override
    public ResponseEntity<UsuarioResponse> salvarSessao(SessaoRequest sessaoRequest) {
        var sessao = sessaoService.salvar(sessaoRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, sessaoCookie.montar(sessao.token()))
                .body(usuarioMapper.toResponse(sessao.usuario()));
    }

    @Override
    public ResponseEntity<Void> deletarSessao(String token) {
        if (token != null) sessaoService.deletar(token);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, sessaoCookie.apagar())
                .build();
    }
}