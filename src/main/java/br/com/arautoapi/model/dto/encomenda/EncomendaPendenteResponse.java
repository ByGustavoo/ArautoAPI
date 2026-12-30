package br.com.arautoapi.model.dto.encomenda;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa uma encomenda que espera retirada.")
public record EncomendaPendenteResponse(

        UUID id,

        EnderecoUnidadeResponse unidade,

        String destinatario,

        int volumes,

        String descricao,

        String transportadora,

        LocalDateTime chegada,

        String recebidaPor,

        @Schema(description = "O ramal atual da unidade")
        String ramal,

        @Schema(description = "Dias no calendário entre a chegada e hoje")
        int diasParada

) {
    public boolean estaParada() {
        return diasParada >= 7;
    }
}