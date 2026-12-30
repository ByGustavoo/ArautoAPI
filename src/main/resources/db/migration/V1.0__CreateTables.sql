CREATE TABLE IF NOT EXISTS arauto.usuarios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(120) NOT NULL,
    usuario VARCHAR(40) NOT NULL,
    senha VARCHAR(60) NOT NULL,
    senha_provisoria BOOLEAN NOT NULL DEFAULT TRUE,
    perfil VARCHAR(10) NOT NULL,
    cargo VARCHAR(20) NOT NULL,
    turno VARCHAR(20),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acesso TIMESTAMPTZ,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT usuarios_nome_preenchido CHECK (char_length(trim(nome)) > 0),
    CONSTRAINT usuarios_usuario_formato CHECK (usuario ~ '^[a-z0-9]+([._-][a-z0-9]+)*$' AND char_length(usuario) >= 3),
    CONSTRAINT usuarios_usuario_unico UNIQUE (usuario),
    CONSTRAINT usuarios_perfil_check CHECK (perfil IN ('PORTEIRO', 'SINDICO')),
    CONSTRAINT usuarios_turno_so_do_porteiro CHECK (perfil = 'PORTEIRO' OR turno IS NULL)
);

CREATE TABLE IF NOT EXISTS arauto.sessoes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token VARCHAR(64) NOT NULL,
    id_usuario UUID NOT NULL,
    ultimo_uso TIMESTAMPTZ NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL,
    CONSTRAINT sessoes_token_unico UNIQUE (token),
    CONSTRAINT sessoes_usuario_fk FOREIGN KEY (id_usuario) REFERENCES arauto.usuarios (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS sessoes_usuario_idx ON arauto.sessoes (id_usuario);

CREATE TABLE IF NOT EXISTS arauto.tentativas_login (
    usuario VARCHAR(255) PRIMARY KEY,
    erros SMALLINT NOT NULL,
    bloqueado_ate TIMESTAMPTZ,
    data_atualizacao TIMESTAMPTZ NOT NULL,
    CONSTRAINT tentativas_login_erros_check CHECK (erros BETWEEN 0 AND 5)
);

CREATE TABLE IF NOT EXISTS arauto.acoes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tipo VARCHAR(12) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    alvo VARCHAR(255),
    id_usuario UUID NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT acoes_tipo_check CHECK (tipo IN ('ENTRADA', 'ENCOMENDA', 'AUTORIZACAO', 'BLOQUEIO', 'CADASTRO', 'TURNO')),
    CONSTRAINT acoes_usuario_fk FOREIGN KEY (id_usuario) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS acoes_usuario_idx ON arauto.acoes (id_usuario);
CREATE INDEX IF NOT EXISTS acoes_data_criacao_idx ON arauto.acoes (data_criacao DESC);
