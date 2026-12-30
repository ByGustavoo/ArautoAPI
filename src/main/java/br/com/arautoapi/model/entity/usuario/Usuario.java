package br.com.arautoapi.model.entity.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.model.entity.autoria.Autoria;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "usuarios", schema = "arauto")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, insertable = false, updatable = false)
    private Long ordem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PerfilUsuario perfil;

    @Column(nullable = false, length = 20)
    private String cargo;

    @Column(length = 20)
    private String turno;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "ultimo_acesso")
    private OffsetDateTime ultimoAcesso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cadastrado_por")
    private Usuario cadastradoPor;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "desativado_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_desativado_por"))
    private Autoria desativacao;

    @ElementCollection
    @Column(name = "nome", nullable = false, length = 120)
    @CollectionTable(name = "nomes_anteriores", schema = "arauto", joinColumns = @JoinColumn(name = "id_usuario"))
    private Set<String> nomesAnteriores = new HashSet<>();

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}