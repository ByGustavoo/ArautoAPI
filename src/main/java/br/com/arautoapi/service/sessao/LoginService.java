package br.com.arautoapi.service.sessao;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.exceptions.CredenciaisInvalidasException;
import br.com.arautoapi.exceptions.MuitasTentativasException;
import br.com.arautoapi.exceptions.SenhaJaTrocadaException;
import br.com.arautoapi.exceptions.SenhaRepetidaException;
import br.com.arautoapi.model.dto.sessao.LoginRequestDTO;
import br.com.arautoapi.model.dto.sessao.NovaSenhaRequestDTO;
import br.com.arautoapi.model.dto.sessao.SessaoAberta;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.acao.AcaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginService {

    private final AcaoService acaoService;
    private final UsuarioMapper usuarioMapper;
    private final SessaoService sessaoService;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;
    private final TentativaLoginService tentativaLoginService;

    @Transactional(noRollbackFor = {CredenciaisInvalidasException.class, MuitasTentativasException.class})
    public SessaoAberta entrar(LoginRequestDTO loginRequestDTO) {
        var usuario = buscarPelaSenha(loginRequestDTO.usuario(), loginRequestDTO.senha());

        return usuario.isSenhaProvisoria()
                ? new SessaoAberta(null, usuarioMapper.toDTO(usuario))
                : sessaoService.salvar(usuario);
    }

    @Transactional(noRollbackFor = {CredenciaisInvalidasException.class, MuitasTentativasException.class})
    public SessaoAberta trocarSenhaProvisoria(NovaSenhaRequestDTO novaSenhaRequestDTO) {
        var usuario = buscarPelaSenha(novaSenhaRequestDTO.usuario(), novaSenhaRequestDTO.senhaProvisoria());

        validarTroca(usuario, novaSenhaRequestDTO);
        usuario.setSenha(passwordEncoder.encode(novaSenhaRequestDTO.novaSenha()));
        usuario.setSenhaProvisoria(false);
        acaoService.salvar(TipoAcao.CADASTRO, "Criou a própria senha", null, usuario);

        return sessaoService.salvar(usuario);
    }

    private Usuario buscarPelaSenha(String login, String senha) {
        tentativaLoginService.validarEspera(login);

        var usuario = usuarioRepository.findByUsuarioAndAtivoTrue(login);
        var senhaGuardada = usuario.map(Usuario::getSenha).orElse("$2a$10$mTJ7HpKct4Ihm1UOYQizRu6OUZRdGS5mJTLBtM8XBoT1VAX1em3Oy");

        if (!passwordEncoder.matches(senha, senhaGuardada) || usuario.isEmpty()) {
            tentativaLoginService.salvarErro(login);
            log.warn("Usuário ou senha incorretos! - Usuário: {}", login);
            throw new CredenciaisInvalidasException("Usuário ou senha incorretos!");
        }

        tentativaLoginService.deletar(login);
        return usuario.get();
    }

    private void validarTroca(Usuario usuario, NovaSenhaRequestDTO novaSenhaRequestDTO) {
        if (!usuario.isSenhaProvisoria()) {
            log.error("A senha provisória já foi trocada!");
            throw new SenhaJaTrocadaException("A senha provisória já foi trocada!");
        }

        if (novaSenhaRequestDTO.novaSenha().equals(novaSenhaRequestDTO.senhaProvisoria())) {
            log.error("A nova senha é igual à provisória!");
            throw new SenhaRepetidaException("Use uma senha diferente da provisória!");
        }
    }
}