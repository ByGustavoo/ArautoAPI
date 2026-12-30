package br.com.arautoapi.service.consulta;

import br.com.arautoapi.enums.StatusConsulta;
import br.com.arautoapi.enums.TipoConsultado;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.consulta.ConsultadoDTO;
import br.com.arautoapi.model.dto.consulta.ContextoConsultaDTO;
import br.com.arautoapi.model.dto.consulta.MoradorConsultadoDTO;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
import br.com.arautoapi.model.dto.consulta.VisitaResponse;
import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import br.com.arautoapi.util.TextoUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PessoaConsultadaService {

    public PessoaConsultadaResponse descrever(ConsultadoDTO consultado, ContextoConsultaDTO contexto) {
        return switch (consultado) {
            case MoradorConsultadoDTO morador -> descreverMorador(morador, contexto);
            case VisitanteDTO visitante -> descreverVisitante(visitante, contexto);
        };
    }

    private PessoaConsultadaResponse descreverVisitante(VisitanteDTO visitante, ContextoConsultaDTO contexto) {
        var bloqueio = buscarBloqueio(visitante.nome(), visitante.placa(), contexto);
        var visitas = contexto.visitasPorPessoa().getOrDefault(visitante.chave(), List.of());
        var autorizacao = contexto.autorizacoesDeHoje().get(TextoUtil.normalizar(visitante.nome()));
        var destino = autorizacao == null ? visitante.unidade() : autorizacao.unidade();

        return new PessoaConsultadaResponse(
                "visitante-" + visitante.chave(),
                visitante.nome(),
                TipoConsultado.valueOf(visitante.tipo().name()),
                visitante.empresa(),
                visitante.documento(),
                visitante.placa(),
                definirStatus(bloqueio, autorizacao, visitas),
                destino == null ? null : contexto.unidades().get(destino),
                visitas,
                autorizacao,
                bloqueio,
                List.of());
    }

    private PessoaConsultadaResponse descreverMorador(MoradorConsultadoDTO morador, ContextoConsultaDTO contexto) {
        var endereco = morador.unidade().unidade();
        var bloqueio = buscarBloqueio(morador.nome(), morador.placa(), contexto);

        return new PessoaConsultadaResponse(
                "morador-" + morador.chaveDaUnidade() + "-" + TextoUtil.normalizar(morador.nome()).replaceAll("\\s+", "-"),
                morador.nome(),
                TipoConsultado.MORADOR,
                null,
                null,
                morador.placa(),
                bloqueio == null ? StatusConsulta.MORADOR : StatusConsulta.BLOQUEADO,
                morador.unidade(),
                contexto.visitasPorUnidade().getOrDefault(endereco, List.of()),
                null,
                bloqueio,
                contexto.encomendasPorUnidade().getOrDefault(endereco, List.of()));
    }

    private BloqueioResponse buscarBloqueio(String nome, String placa, ContextoConsultaDTO contexto) {
        return contexto.bloqueios()
                .stream()
                .filter(bloqueio -> TextoUtil.mesmaPlaca(bloqueio.placa(), placa) || ehDoNome(bloqueio, nome))
                .findFirst()
                .orElse(null);
    }

    private boolean ehDoNome(BloqueioResponse bloqueio, String nome) {
        return bloqueio.nome() != null && TextoUtil.mesmoNome(bloqueio.nome(), nome);
    }

    private StatusConsulta definirStatus(BloqueioResponse bloqueio, AutorizacaoResponse autorizacao, List<VisitaResponse> visitas) {
        if (bloqueio != null) return StatusConsulta.BLOQUEADO;
        if (autorizacao != null) return StatusConsulta.AUTORIZADO;

        return visitas.isEmpty() ? StatusConsulta.NOVO : StatusConsulta.CONHECIDO;
    }
}