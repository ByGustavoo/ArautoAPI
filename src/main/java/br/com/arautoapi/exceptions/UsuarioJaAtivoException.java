package br.com.arautoapi.exceptions;

public class UsuarioJaAtivoException extends RuntimeException {

    public UsuarioJaAtivoException(String mensagem) {
        super(mensagem);
    }
}