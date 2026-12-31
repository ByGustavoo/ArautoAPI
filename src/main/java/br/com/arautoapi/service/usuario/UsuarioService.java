package br.com.arautoapi.service.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.exceptions.NomeRepetidoException;
import br.com.arautoapi.exceptions.ProprioUsuarioException;
import br.com.arautoapi.exceptions.UsuarioDesativadoException;
import br.com.arautoapi.exceptions.UsuarioJaAtivoException;
import br.com.arautoapi.exceptions.UsuarioNaoEncontradoException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDoSistemaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioRequest;
import br.com.arautoapi.model.dto.usuario.UsuariosDoSistemaResponse;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.turno.TurnoService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final AcaoService acaoService;
    private final TurnoService turnoService;
    private final UsuarioMapper usuarioMapper;
    private final PermissaoService permissaoService;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<QuemPodeEntrarResponse> listarQuemPodeEntrar() {
        log.info("Listando quem pode entrar...");
        return usuarioRepository.findByAtivoTrueOrderByOrdem()
                .stream()
                .map(usuarioMapper::toQuemPodeEntrarResponse)
                .toList();
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public UsuariosDoSistemaResponse listar() {
        log.info("Listando os usuários...");
        var usuarios = usuarioRepository.findAllByOrderByAtivoDescPerfilDescOrdem()
                .stream()
                .map(usuarioMapper::toUsuarioDoSistemaResponse)
                .toList();

        return new UsuariosDoSistemaResponse(usuarios, turnoService.buscarAtual().orElse(null));
    }

    @Transactional
    public UsuarioDoSistemaResponse salvar(UsuarioRequest usuarioRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando o usuário... - Perfil: {} - Usuário: [{}]", usuarioRequest.perfil(), usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        validarNomeLivre(usuarioRequest.nome(), null);

        var usuario = usuarioRepository.saveAndFlush(usuarioMapper.toEntity(usuarioRequest, autor));
        registrar("Criou o usuário de", usuario, autor);
        log.info("Usuário salvo! - ID: [{}]", usuario.getId());

        return usuarioMapper.toUsuarioDoSistemaResponse(usuario);
    }

    @Transactional
    public UsuarioDoSistemaResponse atualizar(UUID id, UsuarioRequest usuarioRequest, UsuarioDTO usuarioLogado) {
        log.info("Atualizando o usuário... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        var usuario = buscarAtivo(id);
        validarNomeLivre(usuarioRequest.nome(), id);
        validarPerfil(usuario, usuarioRequest.perfil(), autor);

        guardarNomeAnterior(usuario, usuarioRequest.nome());
        usuario.setCargo(usuarioRequest.perfil().cargoNoGeneroDe(usuario.getCargo()));
        usuarioMapper.atualizar(usuarioRequest, usuario);
        if (usuario.getPerfil() == PerfilUsuario.SINDICO) turnoService.liberar(usuario);
        registrar("Editou o usuário de", usuario, autor);

        return usuarioMapper.toUsuarioDoSistemaResponse(usuario);
    }

    @Transactional
    public void desativar(UUID id, UsuarioDTO usuarioLogado) {
        log.info("Desativando o usuário... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        if (id.equals(autor.getId())) {
            log.error("Você não pode desativar o próprio acesso!");
            throw new ProprioUsuarioException("Você não pode desativar o próprio acesso!");
        }

        var usuario = buscarAtivo(id);
        turnoService.liberar(usuario);
        usuario.setAtivo(false);
        usuario.setDesativacao(new Autoria(autor, OffsetDateTime.now()));
        registrar("Desativou o acesso de", usuario, autor);
    }

    @Transactional
    public void reativar(UUID id, UsuarioDTO usuarioLogado) {
        log.info("Reativando o usuário... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        var usuario = buscar(id);
        if (usuario.isAtivo()) {
            log.error("O usuário já está ativo!");
            throw new UsuarioJaAtivoException("O usuário já está ativo!");
        }

        usuario.setAtivo(true);
        usuario.setDesativacao(null);
        registrar("Reativou o acesso de", usuario, autor);
    }

    private Usuario travarParaMudar(UsuarioDTO usuarioLogado) {
        usuarioRepository.travar();
        return permissaoService.buscarSindico(usuarioLogado);
    }

    private Usuario buscar(UUID id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("O usuário não existe! - ID: [{}]", id);
                    return new UsuarioNaoEncontradoException("O usuário não existe!");
                });
    }

    private Usuario buscarAtivo(UUID id) {
        var usuario = buscar(id);
        if (!usuario.isAtivo()) {
            log.error("O usuário está desativado!");
            throw new UsuarioDesativadoException("O usuário está desativado!");
        }

        return usuario;
    }

    private void validarNomeLivre(String nome, UUID idAtual) {
        var repetido = usuarioRepository.findAllComNomesAnterioresBy()
                .stream()
                .filter(usuario -> !usuario.getId().equals(idAtual))
                .flatMap(usuario -> Stream.concat(Stream.of(usuario.getNome()), usuario.getNomesAnteriores().stream()))
                .anyMatch(usado -> TextoUtil.mesmoNome(usado, nome));

        if (repetido) {
            log.error("Já existe alguém com este nome!");
            throw new NomeRepetidoException("Já existe alguém com este nome!");
        }
    }

    private void validarPerfil(Usuario usuario, PerfilUsuario perfil, Usuario autor) {
        if (usuario.getId().equals(autor.getId()) && perfil != usuario.getPerfil()) {
            log.error("Você não pode mudar o próprio perfil!");
            throw new ProprioUsuarioException("Você não pode mudar o próprio perfil!");
        }
    }

    private void guardarNomeAnterior(Usuario usuario, String nomeNovo) {
        if (nomeNovo.equals(usuario.getNome())) return;

        usuario.getNomesAnteriores().remove(nomeNovo);
        usuario.getNomesAnteriores().add(usuario.getNome());
    }

    private void registrar(String descricao, Usuario usuario, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobrePessoa(TipoAcao.CADASTRO, descricao, usuario.getNome()), autor);
    }
}