package br.com.arautoapi.exceptions;

public class BloqueioRepetidoException extends RuntimeException {

    public BloqueioRepetidoException(String mensagem) {
        super(mensagem);
    }
}