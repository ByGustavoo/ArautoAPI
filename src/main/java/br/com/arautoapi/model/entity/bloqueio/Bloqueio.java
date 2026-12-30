package br.com.arautoapi.model.entity.bloqueio;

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
@Table(name = "bloqueios", schema = "arauto")
public class Bloqueio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 80)
    private String nome;

    @Column(name = "nome_busca", insertable = false, updatable = false)
    private String nomeBusca;

    @Column(length = 8)
    private String placa;

    @Column(name = "placa_busca", insertable = false, updatable = false)
    private String placaBusca;

    @Column(nullable = false)
    private String motivo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_bloqueado_por", nullable = false)
    private Usuario bloqueadoPor;

    @Column(name = "cargo_de_quem_bloqueou", nullable = false, length = 20)
    private String cargoDeQuemBloqueou;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "desbloqueado_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_desbloqueado_por"))
    private Autoria desbloqueio;

    @Column(name = "motivo_do_desbloqueio", length = 200)
    private String motivoDoDesbloqueio;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}