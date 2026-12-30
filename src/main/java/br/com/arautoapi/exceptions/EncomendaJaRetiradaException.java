package br.com.arautoapi.exceptions;

public class EncomendaJaRetiradaException extends RuntimeException {

    public EncomendaJaRetiradaException(String mensagem) {
        super(mensagem);
    }
}