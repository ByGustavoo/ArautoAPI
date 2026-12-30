package br.com.arautoapi.model.dto.portaria;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.turno.TurnoResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Representa os números do menu, do sino e do cabeçalho.")
public record ResumoPortariaResponse(

        int encomendasPendentes,

        @Schema(description = "Pendentes há 7 dias ou mais")
        List<EncomendaPendenteResponse> encomendasParadas,

        int recadosEmAberto,

        int recadosNaoLidos,

        @Schema(description = "Hora do recado em aberto mais novo")
        LocalDateTime recadoMaisNovo,

        TurnoResponse turnoAtual

) {}