package br.com.arautoapi.model.entity.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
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
@Table(name = "usuarios", schema = "arauto")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 40)
    private String usuario;

    @Column(nullable = false, length = 60)
    private String senha;

    @Column(name = "senha_provisoria", nullable = false)
    private boolean senhaProvisoria;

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

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}