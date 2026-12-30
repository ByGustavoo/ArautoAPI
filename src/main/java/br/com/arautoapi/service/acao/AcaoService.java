package br.com.arautoapi.service.acao;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.acao.AcaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AcaoService {

    private final AcaoRepository acaoRepository;

    @Transactional
    public void salvar(TipoAcao tipo, String descricao, String alvo, Usuario usuario) {
        var acao = new Acao();

        acao.setTipo(tipo);
        acao.setAlvo(alvo);
        acao.setUsuario(usuario);
        acao.setDescricao(descricao);

        acaoRepository.save(acao);
    }
}