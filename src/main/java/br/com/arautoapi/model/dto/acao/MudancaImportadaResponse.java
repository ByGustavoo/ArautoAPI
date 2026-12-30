package br.com.arautoapi.model.dto.acao;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa uma linha da planilha que mudou o cadastro.")
public record MudancaImportadaResponse(

        int linha,

        String nome,

        EnderecoUnidadeResponse unidade,

        String mudanca

) {}