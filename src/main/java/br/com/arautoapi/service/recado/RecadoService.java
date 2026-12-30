package br.com.arautoapi.service.recado;

import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.mapper.recado.RecadoMapper;
import br.com.arautoapi.repository.recado.LeituraDeRecadoRepository;
import br.com.arautoapi.repository.recado.RecadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecadoService {

    private final RecadoMapper recadoMapper;
    private final RecadoRepository recadoRepository;
    private final LeituraDeRecadoRepository leituraDeRecadoRepository;

    @Transactional(readOnly = true)
    public List<RecadoResponse> listarEmAberto(UsuarioDTO usuarioLogado) {
        var recados = recadoRepository.findByResolucaoEmIsNullOrderByDataCriacaoDesc();
        var lidos = leituraDeRecadoRepository.buscarIdsLidos(usuarioLogado.id(), recados);

        return recados.stream()
                .map(recado -> recadoMapper.toResponse(recado, lidos.contains(recado.getId())))
                .toList();
    }
}