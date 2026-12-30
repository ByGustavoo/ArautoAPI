package br.com.arautoapi.service.acao;

import br.com.arautoapi.model.dto.acao.AcaoDTO;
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
    public void salvar(AcaoDTO acaoDTO, Usuario usuario) {
        var acao = new Acao();

        acao.setUsuario(usuario);
        acao.setTipo(acaoDTO.tipo());
        acao.setAlvo(acaoDTO.alvo());
        acao.setPlacas(acaoDTO.placas());
        acao.setUnidade(acaoDTO.unidade());
        acao.setPessoas(acaoDTO.pessoas());
        acao.setDescricao(acaoDTO.descricao());

        acaoRepository.save(acao);
    }
}