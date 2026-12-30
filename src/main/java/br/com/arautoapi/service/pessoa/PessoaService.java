package br.com.arautoapi.service.pessoa;

import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.pessoa.Pessoa;
import br.com.arautoapi.model.mapper.pessoa.PessoaMapper;
import br.com.arautoapi.repository.pessoa.PessoaRepository;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.bloqueio.BloqueioService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PessoaService {

    private final PessoaMapper pessoaMapper;
    private final BloqueioService bloqueioService;
    private final PessoaRepository pessoaRepository;
    private final AutorizacaoService autorizacaoService;

    @Transactional(readOnly = true)
    public List<VisitanteDTO> listarVisitantes() {
        return juntar(pessoaRepository.findAllByOrderByNomeBusca().stream());
    }

    @Transactional(readOnly = true)
    public Optional<VisitanteDTO> buscarVisitante(String nome) {
        return juntar(pessoaRepository.findByNomeBusca(TextoUtil.normalizar(nome)).stream())
                .stream()
                .filter(VisitanteDTO::temNome)
                .filter(visitante -> TextoUtil.mesmoNome(visitante.nome(), nome))
                .findFirst();
    }

    @Transactional
    public void guardar(Entrada entrada, String documento) {
        if (TextoUtil.mesmoNome(entrada.getNome(), VisitanteDTO.SEM_NOME)) return;

        pessoaRepository.findByNomeBusca(TextoUtil.normalizar(entrada.getNome())).ifPresentOrElse(
                pessoa -> pessoaMapper.completar(entrada, documento, pessoa),
                () -> pessoaRepository.save(pessoaMapper.toEntity(entrada, documento)));
    }

    private List<VisitanteDTO> juntar(Stream<Pessoa> pessoas) {
        var guardados = pessoas.map(pessoaMapper::toVisitanteDTO);
        var bloqueados = bloqueioService.listar().stream().map(pessoaMapper::toVisitanteDTO);
        var autorizados = autorizacaoService.listar().stream().map(pessoaMapper::toVisitanteDTO);

        return List.copyOf(Stream.of(guardados, autorizados, bloqueados)
                .flatMap(Function.identity())
                .collect(Collectors.toMap(VisitanteDTO::chave, Function.identity(), this::completarPlaca, LinkedHashMap::new))
                .values());
    }

    private VisitanteDTO completarPlaca(VisitanteDTO visitante, VisitanteDTO outro) {
        return visitante.placa() == null ? pessoaMapper.toVisitanteDTO(visitante, outro.placa()) : visitante;
    }
}