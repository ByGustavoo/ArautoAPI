package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa uma unidade com moradores, veículos e vagas.")
public record UnidadeResponse(

        EnderecoUnidadeResponse unidade,

        String ramal,

        @Schema(description = "O titular vem sempre primeiro")
        List<MoradorResponse> moradores,

        List<VeiculoResponse> veiculos,

        List<String> vagas

) {}