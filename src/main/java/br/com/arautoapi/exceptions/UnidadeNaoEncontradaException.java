package br.com.arautoapi.exceptions;

public class UnidadeNaoEncontradaException extends RuntimeException {

    public UnidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}