package br.com.arautoapi.service.preparacao;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.exceptions.NomeRepetidoException;
import br.com.arautoapi.exceptions.PreparacaoIncompletaException;
import br.com.arautoapi.exceptions.SistemaJaPreparadoException;
import br.com.arautoapi.model.dto.preparacao.PreparacaoRequest;
import br.com.arautoapi.model.dto.sessao.SessaoResponse;
import br.com.arautoapi.model.entity.condominio.Condominio;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.condominio.CondominioRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreparacaoService {

    private final UsuarioRepository usuarioRepository;
    private final CondominioRepository condominioRepository;

    @Transactional(readOnly = true)
    public boolean foiPreparado() {
        return condominioRepository.count() > 0;
    }

    @Transactional
    public SessaoResponse salvar(PreparacaoRequest preparacaoRequest) {
        condominioRepository.travar();
        validarPrimeiraVez();
        validarPessoas(preparacaoRequest);

        var sindicos = salvarUsuarios(preparacaoRequest.sindicos(), PerfilUsuario.SINDICO);
        salvarUsuarios(preparacaoRequest.porteiros(), PerfilUsuario.PORTEIRO);
        salvarCondominio(preparacaoRequest.condominio(), sindicos.getFirst());

        log.info("Sistema preparado!");
        return new SessaoResponse(true, null);
    }

    private void validarPrimeiraVez() {
        if (condominioRepository.count() > 0) {
            log.error("O sistema já foi preparado!");
            throw new SistemaJaPreparadoException("O sistema já foi preparado!");
        }
    }

    private void validarPessoas(PreparacaoRequest preparacaoRequest) {
        if (semNinguem(preparacaoRequest.sindicos())) {
            log.error("Preparação sem síndico!");
            throw new PreparacaoIncompletaException("Informe pelo menos um síndico!");
        }

        if (semNinguem(preparacaoRequest.porteiros())) {
            log.error("Preparação sem porteiro!");
            throw new PreparacaoIncompletaException("Informe pelo menos um porteiro!");
        }

        validarRepetidos(Stream.concat(preparacaoRequest.sindicos().stream(), preparacaoRequest.porteiros().stream()).toList());
    }

    private boolean semNinguem(List<String> nomes) {
        return nomes == null || nomes.isEmpty();
    }

    private void validarRepetidos(List<String> nomes) {
        if (nomes.stream().map(this::normalizar).distinct().count() < nomes.size()) {
            log.error("Preparação com nome repetido!");
            throw new NomeRepetidoException("Este nome já foi colocado!");
        }
    }

    private String normalizar(String nome) {
        return Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private List<Usuario> salvarUsuarios(List<String> nomes, PerfilUsuario perfil) {
        return usuarioRepository.saveAll(nomes.stream().map(nome -> montarUsuario(nome, perfil)).toList());
    }

    private Usuario montarUsuario(String nome, PerfilUsuario perfil) {
        var usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setAtivo(true);
        usuario.setPerfil(perfil);
        usuario.setCargo(perfil == PerfilUsuario.SINDICO ? "Síndico" : "Porteiro");

        return usuario;
    }

    private void salvarCondominio(String nome, Usuario sindico) {
        var condominio = new Condominio();

        condominio.setNome(nome);
        condominio.setCadastradoPor(sindico);

        condominioRepository.save(condominio);
    }
}