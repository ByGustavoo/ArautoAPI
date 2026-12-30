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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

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
        return usuarioRepository.findByAtivoTrueOrderByOrdem()
                .stream()
                .map(usuarioMapper::toQuemPodeEntrarResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuariosDoSistemaResponse listar() {
        var usuarios = usuarioRepository.findAllByOrderByAtivoDescPerfilDescOrdem()
                .stream()
                .map(usuarioMapper::toUsuarioDoSistemaResponse)
                .toList();

        return new UsuariosDoSistemaResponse(usuarios, turnoService.buscarAtual().orElse(null));
    }

    @Transactional
    public UsuarioDoSistemaResponse salvar(UsuarioRequest usuarioRequest, UsuarioDTO usuarioLogado) {
        var autor = travarParaMudar(usuarioLogado);
        validarNomeLivre(usuarioRequest.nome(), null);

        var usuario = usuarioRepository.saveAndFlush(montarUsuario(usuarioRequest, autor));
        registrar("Criou o usuário de", usuario, autor);

        return usuarioMapper.toUsuarioDoSistemaResponse(usuario);
    }

    @Transactional
    public UsuarioDoSistemaResponse atualizar(UUID id, UsuarioRequest usuarioRequest, UsuarioDTO usuarioLogado) {
        var autor = travarParaMudar(usuarioLogado);
        var usuario = buscarAtivo(id);
        validarNomeLivre(usuarioRequest.nome(), id);
        validarPerfil(usuario, usuarioRequest.perfil(), autor);

        usuario.setTurno(usuarioRequest.turno());
        mudarNome(usuario, usuarioRequest.nome());
        mudarPerfil(usuario, usuarioRequest.perfil());
        registrar("Editou o usuário de", usuario, autor);

        return usuarioMapper.toUsuarioDoSistemaResponse(usuario);
    }

    @Transactional
    public void desativar(UUID id, UsuarioDTO usuarioLogado) {
        var autor = travarParaMudar(usuarioLogado);
        if (id.equals(autor.getId())) throw new ProprioUsuarioException("Você não pode desativar o próprio acesso!");

        var usuario = buscarAtivo(id);
        turnoService.liberar(usuario);
        usuario.setAtivo(false);
        usuario.setDesativacao(new Autoria(autor, OffsetDateTime.now()));
        registrar("Desativou o acesso de", usuario, autor);
    }

    @Transactional
    public void reativar(UUID id, UsuarioDTO usuarioLogado) {
        var autor = travarParaMudar(usuarioLogado);
        var usuario = buscar(id);
        if (usuario.isAtivo()) throw new UsuarioJaAtivoException("O usuário já está ativo!");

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
                .orElseThrow(() -> new UsuarioNaoEncontradoException("O usuário não existe!"));
    }

    private Usuario buscarAtivo(UUID id) {
        var usuario = buscar(id);
        if (!usuario.isAtivo()) throw new UsuarioDesativadoException("O usuário está desativado!");

        return usuario;
    }

    private void validarNomeLivre(String nome, UUID idAtual) {
        var repetido = usuarioRepository.findAllComNomesAnterioresBy()
                .stream()
                .filter(usuario -> !usuario.getId().equals(idAtual))
                .flatMap(usuario -> Stream.concat(Stream.of(usuario.getNome()), usuario.getNomesAnteriores().stream()))
                .anyMatch(usado -> TextoUtil.mesmoNome(usado, nome));

        if (repetido) throw new NomeRepetidoException("Já existe alguém com este nome!");
    }

    private void validarPerfil(Usuario usuario, PerfilUsuario perfil, Usuario autor) {
        if (usuario.getId().equals(autor.getId()) && perfil != usuario.getPerfil()) {
            throw new ProprioUsuarioException("Você não pode mudar o próprio perfil!");
        }
    }

    private Usuario montarUsuario(UsuarioRequest usuarioRequest, Usuario autor) {
        var usuario = new Usuario();

        usuario.setAtivo(true);
        usuario.setCadastradoPor(autor);
        usuario.setNome(usuarioRequest.nome());
        usuario.setTurno(usuarioRequest.turno());
        usuario.setPerfil(usuarioRequest.perfil());
        usuario.setCargo(usuarioRequest.perfil().cargo());

        return usuario;
    }

    private void mudarNome(Usuario usuario, String nome) {
        if (nome.equals(usuario.getNome())) return;

        usuario.getNomesAnteriores().remove(nome);
        usuario.getNomesAnteriores().add(usuario.getNome());
        usuario.setNome(nome);
    }

    private void mudarPerfil(Usuario usuario, PerfilUsuario perfil) {
        if (perfil == usuario.getPerfil()) return;

        usuario.setPerfil(perfil);
        usuario.setCargo(perfil.cargoNoGeneroDe(usuario.getCargo()));
        if (perfil == PerfilUsuario.SINDICO) turnoService.liberar(usuario);
    }

    private void registrar(String descricao, Usuario usuario, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobrePessoa(TipoAcao.CADASTRO, descricao, usuario.getNome()), autor);
    }
}