package br.com.arautoapi.model.dto.acao;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.entity.unidade.EnderecoUnidade;

import java.util.List;

public record AcaoDTO(

        TipoAcao tipo,

        String descricao,

        String alvo,

        EnderecoUnidade unidade,

        List<String> pessoas,

        List<String> placas

) {

    public static AcaoDTO semAlvo(TipoAcao tipo, String descricao) {
        return new AcaoDTO(tipo, descricao, null, null, List.of(), List.of());
    }

    public static AcaoDTO sobreUnidade(TipoAcao tipo, String descricao, EnderecoUnidade unidade) {
        return new AcaoDTO(tipo, descricao, null, unidade, List.of(), List.of());
    }

    public static AcaoDTO sobreMorador(String descricao, String nome, EnderecoUnidade unidade) {
        return new AcaoDTO(TipoAcao.CADASTRO, descricao, nome, unidade, List.of(nome), List.of());
    }

    public static AcaoDTO sobreVeiculo(String descricao, String placa, EnderecoUnidade unidade) {
        return new AcaoDTO(TipoAcao.CADASTRO, descricao, placa, unidade, List.of(), List.of(placa));
    }

    public static AcaoDTO sobrePessoa(TipoAcao tipo, String descricao, String nome) {
        return new AcaoDTO(tipo, descricao, nome, null, List.of(nome), List.of());
    }
}