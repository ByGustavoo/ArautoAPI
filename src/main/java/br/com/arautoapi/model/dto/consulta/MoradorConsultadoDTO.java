package br.com.arautoapi.model.dto.consulta;

import br.com.arautoapi.model.dto.unidade.UnidadeResponse;

import java.util.List;

public record MoradorConsultadoDTO(

        String nome,

        String placa,

        List<String> placas,

        String chaveDaUnidade,

        UnidadeResponse unidade

) implements ConsultadoDTO {

    @Override
    public boolean temNome() {
        return true;
    }
}