package br.com.arautoapi.exceptions;

public class AutorizacaoNaoEncontradaException extends RuntimeException {

    public AutorizacaoNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}