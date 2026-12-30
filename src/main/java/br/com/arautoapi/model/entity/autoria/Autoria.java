package br.com.arautoapi.model.entity.autoria;

import br.com.arautoapi.model.entity.usuario.Usuario;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Autoria {

    @ManyToOne(fetch = FetchType.LAZY)
    private Usuario por;

    private OffsetDateTime em;
}