package br.com.arautoapi.model.entity.condominio;

import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "condominio", schema = "arauto")
public class Condominio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 60)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cadastrado_por", nullable = false)
    private Usuario cadastradoPor;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "mudado_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_mudado_por"))
    private Autoria mudanca;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}