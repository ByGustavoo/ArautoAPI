package br.com.arautoapi.util;

import br.com.arautoapi.model.entity.unidade.EnderecoUnidade;

import java.util.Comparator;
import java.util.regex.Pattern;

public final class EnderecoUtil {

    public static final Comparator<EnderecoUnidade> ORDEM = Comparator
            .comparing((EnderecoUnidade endereco) -> endereco.getCasa() != null)
            .thenComparing(endereco -> completarNumeros(textoOuVazio(endereco.getBloco())))
            .thenComparing(endereco -> completarNumeros(textoOuVazio(endereco.getApartamento()) + textoOuVazio(endereco.getCasa())));

    private EnderecoUtil() {
    }

    public static String montarChave(EnderecoUnidade endereco) {
        var texto = endereco.getCasa() == null ? endereco.getBloco() + " " + endereco.getApartamento() : "casa " + endereco.getCasa();

        return TextoUtil.normalizar(texto).replaceAll("[^a-z0-9]+", "-");
    }

    private static String textoOuVazio(String texto) {
        return texto == null ? "" : texto;
    }

    private static String completarNumeros(String texto) {
        return Pattern.compile("\\d+").matcher(texto).replaceAll(numero -> "0".repeat(Math.max(0, 6 - numero.group().length())) + numero.group());
    }
}