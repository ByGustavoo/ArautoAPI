package br.com.arautoapi.model.dto.entrada;

import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa os dados de uma entrada.")
public record EntradaRequest(

        String nome,

        TipoPessoa tipo,

        String empresa,

        String placa,

        String documento,

        EnderecoUnidadeRequest unidade,

        @Schema(description = "Morador que liberou")
        String liberadoPor,

        @Schema(description = "Nulo quando a pessoa não estava autorizada")
        UUID idAutorizacao

) {}