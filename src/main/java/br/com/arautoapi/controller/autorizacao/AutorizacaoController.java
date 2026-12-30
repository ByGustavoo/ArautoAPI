package br.com.arautoapi.controller.autorizacao;

import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.consulta.ConsultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/autorizacoes")
public class AutorizacaoController implements AutorizacaoDocs {

    private final ConsultaService consultaService;
    private final AutorizacaoService autorizacaoService;

    @Override
    public ResponseEntity<List<AutorizacaoResponse>> listarAutorizacoes() {
        return ResponseEntity.ok(autorizacaoService.listar());
    }

    @Override
    public ResponseEntity<List<AutorizacaoResponse>> listarEsperados() {
        return ResponseEntity.ok(autorizacaoService.listarEsperados());
    }

    @Override
    public ResponseEntity<PessoaConsultadaResponse> buscarPessoaAutorizada(UUID id) {
        return consultaService.buscarPessoaAutorizada(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Override
    public ResponseEntity<AutorizacaoResponse> salvarAutorizacao(AutorizacaoRequest autorizacaoRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autorizacaoService.salvar(autorizacaoRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<AutorizacaoResponse> atualizarAutorizacao(UUID id, AutorizacaoRequest autorizacaoRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(autorizacaoService.atualizar(id, autorizacaoRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> deletarAutorizacao(UUID id, UsuarioDTO usuarioLogado) {
        autorizacaoService.deletar(id, usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}