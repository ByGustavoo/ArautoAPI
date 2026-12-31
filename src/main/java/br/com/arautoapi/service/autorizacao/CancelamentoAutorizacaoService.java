package br.com.arautoapi.service.autorizacao;

import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.bloqueio.Bloqueio;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.autorizacao.AutorizacaoRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.util.DataUtil;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CancelamentoAutorizacaoService {

    private final AcaoService acaoService;
    private final AutorizacaoRepository autorizacaoRepository;

    @Transactional
    public void cancelar(Autorizacao autorizacao, Usuario autor) {
        autorizacao.setCancelamento(new Autoria(autor, OffsetDateTime.now()));
        acaoService.salvar(AcaoDTO.sobreAutorizacao("Cancelou a autorização de", autorizacao), autor);
    }

    @Transactional
    public void cancelarAtingidas(Bloqueio bloqueio, Usuario autor) {
        log.info("Cancelando as autorizações atingidas pelo bloqueio... - ID do Bloqueio: [{}]", bloqueio.getId());
        autorizacaoRepository.buscarNaoTerminadas(DataUtil.hoje())
                .stream()
                .filter(autorizacao -> foiAtingida(autorizacao, bloqueio))
                .forEach(autorizacao -> cancelar(autorizacao, autor));
    }

    private boolean foiAtingida(Autorizacao autorizacao, Bloqueio bloqueio) {
        var mesmoNome = bloqueio.getNome() != null && TextoUtil.mesmoNome(bloqueio.getNome(), autorizacao.getNome());

        return mesmoNome || TextoUtil.mesmaPlaca(bloqueio.getPlaca(), autorizacao.getPlaca());
    }
}