package br.com.arautoapi.model.dto.turno;

import br.com.arautoapi.model.dto.recado.RecadoResolvidoResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a tela de Recados e a passagem do turno.")
public record PassagemDeTurnoResponse(

        @Schema(description = "Nulo quando não há ninguém na portaria")
        TurnoResponse turno,

        List<QuemPodeEntrarResponse> quemPodeAssumir,

        NumerosDoTurnoResponse numeros,

        List<RecadoResponse> emAberto,

        @Schema(description = "Dos últimos 7 dias")
        List<RecadoResolvidoResponse> resolvidos,

        int autorizadosPorChegar,

        int encomendasPendentes,

        @Schema(description = "Pendentes há 7 dias ou mais")
        int encomendasParadas

) {}