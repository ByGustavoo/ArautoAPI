package br.com.arautoapi.exceptions;

public class EncomendaNaoEncontradaException extends RuntimeException {

    public EncomendaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}