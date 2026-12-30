package br.com.arautoapi.exceptions;

public class EntradaNaoRegistradaException extends RuntimeException {

    public EntradaNaoRegistradaException(String mensagem) {
        super(mensagem);
    }
}