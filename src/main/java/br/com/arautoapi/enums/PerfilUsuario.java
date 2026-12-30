package br.com.arautoapi.enums;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum PerfilUsuario {

    SINDICO("Síndico", "Síndica"),
    PORTEIRO("Porteiro", "Porteira");

    private final String masculino;
    private final String feminino;

    public String cargo() {
        return masculino;
    }

    public String cargoNoGeneroDe(String cargoAtual) {
        return cargoAtual.endsWith("a") ? feminino : masculino;
    }
}