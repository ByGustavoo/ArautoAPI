package br.com.arautoapi.controller.turno;

import br.com.arautoapi.config.SessaoCookie;
import br.com.arautoapi.model.dto.sessao.SessaoAbertaDTO;
import br.com.arautoapi.model.dto.turno.PassagemDeTurnoResponse;
import br.com.arautoapi.model.dto.turno.TurnoRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.service.sessao.SessaoService;
import br.com.arautoapi.service.turno.PassagemDeTurnoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/turnos")
public class TurnoController implements TurnoDocs {

    private final SessaoCookie sessaoCookie;
    private final SessaoService sessaoService;
    private final UsuarioMapper usuarioMapper;
    private final PassagemDeTurnoService passagemDeTurnoService;

    @Override
    public ResponseEntity<PassagemDeTurnoResponse> buscarTurnoAtual(UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(passagemDeTurnoService.buscar(usuarioLogado));
    }

    @Override
    public ResponseEntity<UsuarioResponse> salvarTurno(TurnoRequest turnoRequest, String token, UsuarioDTO usuarioLogado) {
        var sessao = sessaoService.passarTurno(turnoRequest, new SessaoAbertaDTO(token, usuarioLogado));

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, sessaoCookie.montar(sessao.token()))
                .body(usuarioMapper.toResponse(sessao.usuario()));
    }
}