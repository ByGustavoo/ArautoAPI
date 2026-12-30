package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.model.dto.unidade.AtualizarUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.PaginaDaUnidadeResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeDaListaResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.unidade.PaginaUnidadeService;
import br.com.arautoapi.service.unidade.UnidadeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/unidades")
public class UnidadeController implements UnidadeDocs {

    private final UnidadeService unidadeService;
    private final PaginaUnidadeService paginaUnidadeService;

    @Override
    public ResponseEntity<List<UnidadeDaListaResponse>> listarUnidades() {
        return ResponseEntity.ok(unidadeService.listar());
    }

    @Override
    public ResponseEntity<PaginaDaUnidadeResponse> buscarUnidade(String chave) {
        return ResponseEntity.ok(paginaUnidadeService.buscar(chave));
    }

    @Override
    public ResponseEntity<UnidadeResponse> salvarUnidade(UnidadeRequest unidadeRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(unidadeService.salvar(unidadeRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<UnidadeResponse> atualizarUnidade(String chave, AtualizarUnidadeRequest atualizarUnidadeRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(unidadeService.atualizar(chave, atualizarUnidadeRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> deletarUnidade(String chave, UsuarioDTO usuarioLogado) {
        unidadeService.deletar(chave, usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}