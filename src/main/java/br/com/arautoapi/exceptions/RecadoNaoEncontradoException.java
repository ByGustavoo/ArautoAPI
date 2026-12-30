package br.com.arautoapi.exceptions;

public class RecadoNaoEncontradoException extends RuntimeException {

    public RecadoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}