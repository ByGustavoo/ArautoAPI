package br.com.arautoapi.model.dto.entrada;

import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de uma entrada negada.")
public record EntradaNegadaRequest(

        String nome,

        TipoPessoa tipo,

        String empresa,

        String placa,

        String documento,

        EnderecoUnidadeRequest unidade,

        String motivo

) {}