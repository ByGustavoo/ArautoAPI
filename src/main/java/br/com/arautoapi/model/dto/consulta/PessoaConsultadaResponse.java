package br.com.arautoapi.model.dto.consulta;

import br.com.arautoapi.enums.StatusConsulta;
import br.com.arautoapi.enums.TipoConsultado;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa uma pessoa encontrada na busca da Portaria.")
public record PessoaConsultadaResponse(

        String id,

        String nome,

        TipoConsultado tipo,

        String empresa,

        String documento,

        String placa,

        StatusConsulta status,

        UnidadeResponse destino,

        @Schema(description = "Do visitante, as dele. Do morador, as da unidade")
        List<VisitaResponse> visitas,

        @Schema(description = "A que vale hoje")
        AutorizacaoResponse autorizacao,

        BloqueioResponse bloqueio,

        List<EncomendaPendenteResponse> encomendas

) {}