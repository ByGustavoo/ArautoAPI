package br.com.arautoapi.service.unidade;

import br.com.arautoapi.exceptions.MoradorNaoEncontradoException;
import br.com.arautoapi.exceptions.MoradorRepetidoException;
import br.com.arautoapi.exceptions.TitularObrigatorioException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.unidade.MoradorRequest;
import br.com.arautoapi.model.dto.unidade.RemocaoDeMoradorDTO;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.unidade.Morador;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.unidade.MoradorMapper;
import br.com.arautoapi.repository.unidade.MoradorRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MoradorService {

    private final AcaoService acaoService;
    private final MoradorMapper moradorMapper;
    private final UnidadeService unidadeService;
    private final MoradorRepository moradorRepository;

    @Transactional
    public UnidadeResponse salvar(String chave, MoradorRequest moradorRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando o morador... - Unidade: {} - Usuário: [{}]", chave, usuarioLogado.id());
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var unidade = unidadeService.buscar(chave);
        var outros = moradorRepository.findByUnidadeOrderByTitularDescOrdem(unidade);
        validarNomeLivre(outros, moradorRequest.nome());

        var assume = definirTitular(outros, moradorRequest.titular());
        var morador = moradorMapper.toEntity(moradorRequest, unidade);
        morador.setTitular(assume);
        moradorRepository.save(morador);
        registrar("Adicionou o cadastro de", morador, autor);
        log.info("Morador salvo! - ID: [{}]", morador.getId());

        return unidadeService.detalhar(unidade);
    }

    @Transactional
    public UnidadeResponse atualizar(String chave, UUID id, MoradorRequest moradorRequest, UsuarioDTO usuarioLogado) {
        log.info("Atualizando o morador... - ID: [{}] - Unidade: {} - Usuário: [{}]", id, chave, usuarioLogado.id());
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var unidade = unidadeService.buscar(chave);
        var moradores = moradorRepository.findByUnidadeOrderByTitularDescOrdem(unidade);
        var morador = buscar(moradores, id);
        var outros = listarOutros(moradores, morador);
        validarNomeLivre(outros, moradorRequest.nome());

        var descricao = descreverMudanca(morador, moradorRequest);
        var assume = definirTitular(outros, moradorRequest.titular());
        moradorMapper.atualizar(moradorRequest, morador);
        morador.setTitular(assume);
        registrar(descricao, morador, autor);

        return unidadeService.detalhar(unidade);
    }

    @Transactional
    public void deletar(RemocaoDeMoradorDTO remocaoDeMoradorDTO, UsuarioDTO usuarioLogado) {
        log.info("Deletando o morador... - ID: [{}] - Usuário: [{}]", remocaoDeMoradorDTO.idMorador(), usuarioLogado.id());
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var unidade = unidadeService.buscar(remocaoDeMoradorDTO.chave());
        var moradores = moradorRepository.findByUnidadeOrderByTitularDescOrdem(unidade);
        var morador = buscar(moradores, remocaoDeMoradorDTO.idMorador());
        var novoTitular = escolherNovoTitular(morador, listarOutros(moradores, morador), remocaoDeMoradorDTO.idNovoTitular());

        moradorRepository.delete(morador);
        moradorRepository.flush();
        novoTitular.ifPresent(assume -> assume.setTitular(true));
        registrar("Removeu o cadastro de", morador, autor);
    }

    private Morador buscar(List<Morador> moradores, UUID id) {
        return moradores.stream()
                .filter(morador -> morador.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("A pessoa não mora mais na unidade! - ID: [{}]", id);
                    return new MoradorNaoEncontradoException("A pessoa não mora mais na unidade!");
                });
    }

    private List<Morador> listarOutros(List<Morador> moradores, Morador morador) {
        return moradores.stream().filter(outro -> outro != morador).toList();
    }

    private void validarNomeLivre(List<Morador> outros, String nome) {
        if (outros.stream().anyMatch(outro -> TextoUtil.mesmoNome(outro.getNome(), nome))) {
            log.error("A pessoa já mora na unidade!");
            throw new MoradorRepetidoException("A pessoa já mora na unidade!");
        }
    }

    private boolean definirTitular(List<Morador> outros, boolean querSerTitular) {
        var titularAtual = outros.stream().filter(Morador::isTitular).findFirst();
        if (titularAtual.isEmpty()) return true;

        if (querSerTitular) {
            titularAtual.get().setTitular(false);
            moradorRepository.flush();
        }

        return querSerTitular;
    }

    private Optional<Morador> escolherNovoTitular(Morador morador, List<Morador> outros, UUID idNovoTitular) {
        if (!morador.isTitular() || outros.isEmpty()) return Optional.empty();

        return Optional.of(outros.stream()
                .filter(outro -> outro.getId().equals(idNovoTitular))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Escolha quem passa a ser titular!");
                    return new TitularObrigatorioException("Escolha quem passa a ser titular!");
                }));
    }

    private String descreverMudanca(Morador morador, MoradorRequest moradorRequest) {
        var soOTelefone = morador.getNome().equals(moradorRequest.nome())
                && morador.isTitular() == moradorRequest.titular()
                && !Objects.equals(morador.getTelefone(), moradorRequest.telefone());

        return soOTelefone ? "Mudou o telefone de" : "Editou o cadastro de";
    }

    private void registrar(String descricao, Morador morador, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobreMorador(descricao, morador.getNome(), morador.getUnidade().getEndereco()), autor);
    }
}