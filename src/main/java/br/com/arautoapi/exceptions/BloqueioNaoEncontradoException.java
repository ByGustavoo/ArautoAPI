package br.com.arautoapi.exceptions;

public class BloqueioNaoEncontradoException extends RuntimeException {

    public BloqueioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}