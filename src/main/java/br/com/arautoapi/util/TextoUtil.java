package br.com.arautoapi.util;

import java.text.Normalizer;
import java.util.Locale;

public final class TextoUtil {

    private TextoUtil() {
    }

    public static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .strip();
    }

    public static boolean mesmoNome(String nome, String outroNome) {
        return normalizar(nome).equals(normalizar(outroNome));
    }
}