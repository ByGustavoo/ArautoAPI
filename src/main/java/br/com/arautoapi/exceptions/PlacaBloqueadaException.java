package br.com.arautoapi.exceptions;

public class PlacaBloqueadaException extends RuntimeException {

    public PlacaBloqueadaException(String mensagem) {
        super(mensagem);
    }
}