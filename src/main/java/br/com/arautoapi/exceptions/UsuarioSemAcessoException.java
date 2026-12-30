package br.com.arautoapi.exceptions;

public class UsuarioSemAcessoException extends RuntimeException {

    public UsuarioSemAcessoException(String mensagem) {
        super(mensagem);
    }
}