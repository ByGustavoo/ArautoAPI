package br.com.arautoapi.model.dto.acao;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.bloqueio.Bloqueio;
import br.com.arautoapi.model.entity.encomenda.Encomenda;
import br.com.arautoapi.model.entity.entrada.Entrada;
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

    public static AcaoDTO sobreRecadoNovo() {
        return new AcaoDTO(TipoAcao.TURNO, "Deixou um recado para", "o próximo turno", null, List.of(), List.of());
    }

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

    public static AcaoDTO sobreAutorizacao(String descricao, Autorizacao autorizacao) {
        return new AcaoDTO(
                TipoAcao.AUTORIZACAO,
                descricao,
                autorizacao.getNome(),
                autorizacao.getUnidade().getEndereco(),
                List.of(autorizacao.getNome(), autorizacao.getQuemPediu()),
                listarPreenchido(autorizacao.getPlaca()));
    }

    public static AcaoDTO sobreEntrada(String descricao, Entrada entrada) {
        return new AcaoDTO(
                TipoAcao.ENTRADA,
                descricao,
                entrada.getNome(),
                entrada.getUnidade() == null ? null : entrada.getUnidade().getEndereco(),
                List.of(entrada.getNome()),
                listarPreenchido(entrada.getPlaca()));
    }

    public static AcaoDTO sobreChegada(String descricao, Encomenda encomenda) {
        return new AcaoDTO(
                TipoAcao.ENCOMENDA,
                descricao,
                encomenda.getDestinatario(),
                encomenda.getUnidade().getEndereco(),
                List.of(encomenda.getDestinatario()),
                List.of());
    }

    public static AcaoDTO sobreRetirada(String descricao, Encomenda encomenda) {
        return new AcaoDTO(
                TipoAcao.ENCOMENDA,
                descricao,
                encomenda.getRetiradaPor(),
                encomenda.getUnidade().getEndereco(),
                List.of(encomenda.getRetiradaPor(), encomenda.getDestinatario()),
                List.of());
    }

    public static AcaoDTO sobreBloqueio(String verbo, Bloqueio bloqueio) {
        var soPlaca = bloqueio.getNome() == null;

        return new AcaoDTO(
                TipoAcao.BLOQUEIO,
                soPlaca ? verbo + " a placa" : verbo,
                soPlaca ? bloqueio.getPlaca() : bloqueio.getNome(),
                null,
                listarPreenchido(bloqueio.getNome()),
                listarPreenchido(bloqueio.getPlaca()));
    }

    public static AcaoDTO sobrePessoa(TipoAcao tipo, String descricao, String nome) {
        return new AcaoDTO(tipo, descricao, nome, null, List.of(nome), List.of());
    }

    private static List<String> listarPreenchido(String texto) {
        return texto == null ? List.of() : List.of(texto);
    }
}