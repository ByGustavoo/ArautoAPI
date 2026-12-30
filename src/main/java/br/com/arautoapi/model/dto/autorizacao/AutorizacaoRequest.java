package br.com.arautoapi.model.dto.autorizacao;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de uma autorização.")
public record AutorizacaoRequest(

        String nome,

        String placa,

        EnderecoUnidadeRequest unidade,

        @Schema(description = "Morador que pediu a autorização")
        String quemPediu,

        ValidadeRequest validade

) {}