package br.com.arautoapi.exceptions;

public class NomeRepetidoException extends RuntimeException {

    public NomeRepetidoException(String mensagem) {
        super(mensagem);
    }
}