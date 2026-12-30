DROP TABLE IF EXISTS arauto.tentativas_login;

ALTER TABLE arauto.usuarios
    DROP COLUMN IF EXISTS usuario,
    DROP COLUMN IF EXISTS senha,
    DROP COLUMN IF EXISTS senha_provisoria,
    ADD COLUMN IF NOT EXISTS ordem BIGINT GENERATED ALWAYS AS IDENTITY;

CREATE TABLE IF NOT EXISTS arauto.condominio (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(60) NOT NULL,
    id_cadastrado_por UUID NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT condominio_nome_preenchido CHECK (char_length(trim(nome)) > 0),
    CONSTRAINT condominio_cadastrado_por_fk FOREIGN KEY (id_cadastrado_por) REFERENCES arauto.usuarios (id)
);

CREATE UNIQUE INDEX IF NOT EXISTS condominio_so_um_idx ON arauto.condominio ((TRUE));

CREATE TABLE IF NOT EXISTS arauto.turnos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_porteiro UUID NOT NULL,
    inicio TIMESTAMPTZ NOT NULL,
    fim TIMESTAMPTZ,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT turnos_fim_depois_do_inicio CHECK (fim >= inicio),
    CONSTRAINT turnos_porteiro_fk FOREIGN KEY (id_porteiro) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS turnos_porteiro_idx ON arauto.turnos (id_porteiro);
CREATE UNIQUE INDEX IF NOT EXISTS turnos_so_um_aberto_idx ON arauto.turnos ((TRUE)) WHERE fim IS NULL;