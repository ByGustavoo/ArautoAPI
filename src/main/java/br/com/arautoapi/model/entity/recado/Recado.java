package br.com.arautoapi.model.entity.recado;

import br.com.arautoapi.enums.CategoriaRecado;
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
@Table(name = "recados", schema = "arauto")
public class Recado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CategoriaRecado categoria;

    @Column(nullable = false, length = 200)
    private String texto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_autor", nullable = false)
    private Usuario autor;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "resolvido_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_resolvido_por"))
    private Autoria resolucao;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}