package br.com.arautoapi.service.acao;

import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.acao.RegistroDeAcoesResponse;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.acao.AcaoMapper;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AcaoService {

    private final AcaoMapper acaoMapper;
    private final UsuarioMapper usuarioMapper;
    private final AcaoRepository acaoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RegistroDeAcoesResponse buscar(PeriodoDTO periodo) {
        log.info("Listando as ações... - Início: {} - Fim: {}", periodo.inicio(), periodo.fim());
        var inicio = DataUtil.inicioDoDia(periodo.inicio());
        var fim = DataUtil.inicioDoDia(periodo.fim().plusDays(1));

        var acoes = acaoRepository.buscarNoPeriodo(inicio, fim)
                .stream()
                .map(acaoMapper::toResponse)
                .toList();
        var usuarios = usuarioRepository.findAllByOrderByAtivoDescPerfilDescOrdem()
                .stream()
                .map(usuarioMapper::toUsuarioDoRegistroResponse)
                .toList();

        return new RegistroDeAcoesResponse(acoes, usuarios);
    }

    @Transactional
    public void salvar(AcaoDTO acaoDTO, Usuario usuario) {
        acaoRepository.save(acaoMapper.toEntity(acaoDTO, usuario));
    }
}