ALTER TABLE arauto.condominio
    ADD COLUMN IF NOT EXISTS id_mudado_por UUID,
    ADD COLUMN IF NOT EXISTS mudado_em TIMESTAMPTZ,
    ADD CONSTRAINT condominio_mudado_por_fk FOREIGN KEY (id_mudado_por) REFERENCES arauto.usuarios (id),
    ADD CONSTRAINT condominio_mudanca_completa CHECK ((id_mudado_por IS NULL) = (mudado_em IS NULL));

ALTER TABLE arauto.usuarios
    ADD COLUMN IF NOT EXISTS id_cadastrado_por UUID,
    ADD COLUMN IF NOT EXISTS id_desativado_por UUID,
    ADD COLUMN IF NOT EXISTS desativado_em TIMESTAMPTZ;

UPDATE arauto.usuarios SET desativado_em = data_atualizacao WHERE NOT ativo;

ALTER TABLE arauto.usuarios
    ADD CONSTRAINT usuarios_cadastrado_por_fk FOREIGN KEY (id_cadastrado_por) REFERENCES arauto.usuarios (id),
    ADD CONSTRAINT usuarios_desativado_por_fk FOREIGN KEY (id_desativado_por) REFERENCES arauto.usuarios (id),
    ADD CONSTRAINT usuarios_desativacao_completa CHECK (ativo = (desativado_em IS NULL) AND (NOT ativo OR id_desativado_por IS NULL));

CREATE TABLE IF NOT EXISTS arauto.nomes_anteriores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_usuario UUID NOT NULL,
    nome VARCHAR(120) NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT nomes_anteriores_unico UNIQUE (id_usuario, nome),
    CONSTRAINT nomes_anteriores_usuario_fk FOREIGN KEY (id_usuario) REFERENCES arauto.usuarios (id) ON DELETE CASCADE
);

ALTER TABLE arauto.acoes
    ADD COLUMN IF NOT EXISTS bloco VARCHAR(3),
    ADD COLUMN IF NOT EXISTS apartamento VARCHAR(4),
    ADD COLUMN IF NOT EXISTS casa VARCHAR(4),
    ADD COLUMN IF NOT EXISTS pessoas TEXT[] NOT NULL DEFAULT '{}',
    ADD COLUMN IF NOT EXISTS placas TEXT[] NOT NULL DEFAULT '{}',
    ADD CONSTRAINT acoes_unidade_check CHECK ((bloco IS NULL) = (apartamento IS NULL) AND (bloco IS NULL OR casa IS NULL));

UPDATE arauto.acoes SET pessoas = ARRAY[alvo::TEXT] WHERE tipo = 'TURNO' AND alvo IS NOT NULL;