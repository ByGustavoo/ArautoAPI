package br.com.arautoapi.service.condominio;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.condominio.CondominioRequest;
import br.com.arautoapi.model.dto.condominio.CondominioResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.condominio.Condominio;
import br.com.arautoapi.model.mapper.condominio.CondominioMapper;
import br.com.arautoapi.repository.condominio.CondominioRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.usuario.PermissaoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CondominioService {

    private final AcaoService acaoService;
    private final CondominioMapper condominioMapper;
    private final PermissaoService permissaoService;
    private final CondominioRepository condominioRepository;

    @Transactional(readOnly = true)
    public Optional<CondominioResponse> buscar() {
        log.info("Buscando o condomínio...");
        return condominioRepository.findFirstBy().map(condominioMapper::toResponse);
    }

    @Transactional
    public CondominioResponse atualizar(CondominioRequest condominioRequest, UsuarioDTO usuarioLogado) {
        log.info("Atualizando o condomínio... - Usuário: [{}]", usuarioLogado.id());
        condominioRepository.travar();

        var nome = condominioRequest.nome().strip().replaceAll("\\s+", " ");
        var condominio = condominioRepository.findFirstBy()
                .orElseThrow(() -> {
                    log.error("O condomínio ainda não foi cadastrado!");
                    return new EntityNotFoundException("O condomínio ainda não foi cadastrado!");
                });

        if (!nome.equals(condominio.getNome())) mudarNome(condominio, nome, usuarioLogado);

        return condominioMapper.toResponse(condominio);
    }

    private void mudarNome(Condominio condominio, String nome, UsuarioDTO usuarioLogado) {
        var autor = permissaoService.buscarSindico(usuarioLogado);
        var acaoDTO = new AcaoDTO(
                TipoAcao.CADASTRO,
                "Mudou o nome do condomínio de " + condominio.getNome() + " para",
                nome,
                null,
                List.of(nome, condominio.getNome()),
                List.of());

        condominio.setNome(nome);
        condominio.setMudanca(new Autoria(autor, OffsetDateTime.now()));
        acaoService.salvar(acaoDTO, autor);
    }
}