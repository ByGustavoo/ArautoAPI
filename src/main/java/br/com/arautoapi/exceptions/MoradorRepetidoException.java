package br.com.arautoapi.exceptions;

public class MoradorRepetidoException extends RuntimeException {

    public MoradorRepetidoException(String mensagem) {
        super(mensagem);
    }
}