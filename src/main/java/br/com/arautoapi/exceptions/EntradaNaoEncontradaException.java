package br.com.arautoapi.exceptions;

public class EntradaNaoEncontradaException extends RuntimeException {

    public EntradaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}