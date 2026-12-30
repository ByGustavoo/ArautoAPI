package br.com.arautoapi.model.dto.consulta;

import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import br.com.arautoapi.util.TextoUtil;

import java.util.List;

public record VisitanteDTO(

        String nome,

        TipoPessoa tipo,

        String empresa,

        String documento,

        String placa,

        EnderecoUnidadeResponse unidade

) implements ConsultadoDTO {

    public static final String SEM_NOME = "Pessoa não identificada";

    public static String montarChave(String nome, String placa) {
        var texto = TextoUtil.mesmoNome(nome, SEM_NOME) ? nome + " " + TextoUtil.normalizarPlaca(placa) : nome;

        return TextoUtil.normalizar(texto).replaceAll("\\s+", "-");
    }

    public String chave() {
        return montarChave(nome, placa);
    }

    @Override
    public boolean temNome() {
        return !TextoUtil.mesmoNome(nome, SEM_NOME);
    }

    @Override
    public List<String> placas() {
        return placa == null ? List.of() : List.of(placa);
    }
}