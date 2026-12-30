package br.com.arautoapi.service.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrimeiroSindicoService implements ApplicationRunner {

    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;

    @Value("${arautoapi.primeiro-sindico.nome}")
    private String nome;

    @Value("${arautoapi.primeiro-sindico.usuario}")
    private String usuario;

    @Value("${arautoapi.primeiro-sindico.senha-provisoria}")
    private String senhaProvisoria;

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        if (usuarioRepository.existsByPerfil(PerfilUsuario.SINDICO)) return;

        if (nome.isBlank() || usuario.isBlank() || senhaProvisoria.isBlank()) {
            throw new IllegalStateException("O banco ainda não tem síndico! Informe SINDICO_NOME, SINDICO_USUARIO e SINDICO_SENHA_PROVISORIA!");
        }

        usuarioRepository.save(montarSindico());
        log.info("Primeiro síndico criado! - Usuário: {}", usuario);
    }

    private Usuario montarSindico() {
        var sindico = new Usuario();

        sindico.setNome(nome);
        sindico.setAtivo(true);
        sindico.setUsuario(usuario);
        sindico.setCargo("Síndico");
        sindico.setSenhaProvisoria(true);
        sindico.setPerfil(PerfilUsuario.SINDICO);
        sindico.setSenha(passwordEncoder.encode(senhaProvisoria));

        return sindico;
    }
}