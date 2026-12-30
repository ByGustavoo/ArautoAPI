package br.com.arautoapi.service.consulta;

import br.com.arautoapi.util.TextoUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

@Service
public class ComparacaoService {

    public boolean placaCombina(String placa, String busca) {
        var procurada = TextoUtil.normalizarPlaca(busca);
        if (placa == null || procurada.length() < 3) return false;

        var inteira = TextoUtil.normalizarPlaca(placa);
        return busca.chars().anyMatch(Character::isDigit) ? inteira.contains(procurada) : inteira.startsWith(procurada);
    }

    public boolean nomeCombina(String nome, String busca) {
        return todasAsPalavras(nome, busca, (palavra, procurada) -> palavra.startsWith(procurada));
    }

    public boolean nomeParecido(String nome, String busca) {
        return todasAsPalavras(nome, busca, this::palavraParecida);
    }

    public boolean primeiroNomeParecido(String nome, String busca) {
        var doNome = separarPalavras(nome);
        var procuradas = separarPalavras(busca);

        return !procuradas.isEmpty() && !doNome.isEmpty() && palavraParecida(doNome.getFirst(), procuradas.getFirst());
    }

    private boolean todasAsPalavras(String nome, String busca, BiPredicate<String, String> comparacao) {
        var doNome = separarPalavras(nome);
        var procuradas = separarPalavras(busca);

        return !procuradas.isEmpty() && procuradas.stream()
                .allMatch(procurada -> doNome.stream().anyMatch(palavra -> comparacao.test(palavra, procurada)));
    }

    private List<String> separarPalavras(String texto) {
        return Pattern.compile("[\\s-]+")
                .splitAsStream(TextoUtil.normalizar(texto))
                .filter(palavra -> !palavra.isEmpty())
                .toList();
    }

    private boolean palavraParecida(String palavra, String procurada) {
        if (palavra.startsWith(procurada)) return true;
        if (procurada.length() < 4 || palavra.charAt(0) != procurada.charAt(0)) return false;

        return IntStream.rangeClosed(procurada.length() - 1, procurada.length() + 1)
                .mapToObj(tamanho -> palavra.substring(0, Math.min(tamanho, palavra.length())))
                .anyMatch(comeco -> calcularDistancia(procurada, comeco) <= 1);
    }

    private int calcularDistancia(String texto, String outroTexto) {
        var anterior = IntStream.rangeClosed(0, outroTexto.length()).toArray();

        for (var linha = 1; linha <= texto.length(); linha++) {
            var atual = new int[outroTexto.length() + 1];
            atual[0] = linha;

            for (var coluna = 1; coluna <= outroTexto.length(); coluna++) {
                var troca = texto.charAt(linha - 1) == outroTexto.charAt(coluna - 1) ? 0 : 1;
                atual[coluna] = Math.min(anterior[coluna - 1] + troca, Math.min(anterior[coluna], atual[coluna - 1]) + 1);
            }

            anterior = atual;
        }

        return anterior[outroTexto.length()];
    }
}