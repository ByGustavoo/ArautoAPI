package br.com.arautoapi.exceptions;

public class SenhaJaTrocadaException extends RuntimeException {

    public SenhaJaTrocadaException(String mensagem) {
        super(mensagem);
    }
}