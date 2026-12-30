package br.com.arautoapi.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum PerfilUsuario {

    SINDICO("Síndico", "Síndica"),
    PORTEIRO("Porteiro", "Porteira");

    @Getter
    private final String cargo;

    private final String cargoFeminino;

    public String cargoNoGeneroDe(String cargoAtual) {
        return cargoAtual.endsWith("a") ? cargoFeminino : cargo;
    }
}