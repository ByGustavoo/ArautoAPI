package br.com.arautoapi.model.dto.unidade;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a página de uma unidade.")
public record PaginaDaUnidadeResponse(

        UnidadeResponse unidade,

        List<RegistroDeEntradaResponse> entradas,

        List<EncomendaPendenteResponse> encomendasPendentes,

        List<RetiradaResponse> encomendasRetiradas,

        @Schema(description = "Verdadeiro só quando nada está ligado à unidade")
        boolean podeExcluir

) {}