package br.com.arautoapi.model.dto.acao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa o que uma planilha mudou.")
public record ImportacaoResponse(

        String arquivo,

        List<MudancaImportadaResponse> mudancas

) {}