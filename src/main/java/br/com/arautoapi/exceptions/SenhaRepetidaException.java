package br.com.arautoapi.exceptions;

public class SenhaRepetidaException extends RuntimeException {

    public SenhaRepetidaException(String mensagem) {
        super(mensagem);
    }
}