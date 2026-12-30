package br.com.arautoapi.exceptions;

public class TitularObrigatorioException extends RuntimeException {

    public TitularObrigatorioException(String mensagem) {
        super(mensagem);
    }
}