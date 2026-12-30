package br.com.arautoapi.model.dto.portaria;

import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.entrada.EntradaResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa o que a Portaria mostra na abertura.")
public record PainelPortariaResponse(

        @Schema(description = "Inclusive de quem já entrou")
        List<AutorizacaoResponse> autorizacoesDeHoje,

        List<EntradaResponse> entradasDeHoje,

        List<RecadoResponse> recadosEmAberto,

        List<EncomendaPendenteResponse> encomendasPendentes

) {}