package br.com.arautoapi.exceptions;

public class MoradorNaoEncontradoException extends RuntimeException {

    public MoradorNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}