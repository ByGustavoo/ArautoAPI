package br.com.arautoapi.model.entity.sessao;

import br.com.arautoapi.model.entity.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "sessoes", schema = "arauto")
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 64)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "ultimo_uso", nullable = false)
    private OffsetDateTime ultimoUso;

    @Column(name = "data_criacao", nullable = false)
    private OffsetDateTime dataCriacao;
}