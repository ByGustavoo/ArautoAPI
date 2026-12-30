CREATE OR REPLACE FUNCTION arauto.normalizar_nome(nome TEXT) RETURNS TEXT
    LANGUAGE SQL IMMUTABLE PARALLEL SAFE
    RETURN lower(regexp_replace(normalize(btrim(nome), NFD), '[\u0300-\u036F]', '', 'g'));

CREATE OR REPLACE FUNCTION arauto.normalizar_placa(placa TEXT) RETURNS TEXT
    LANGUAGE SQL IMMUTABLE PARALLEL SAFE
    RETURN regexp_replace(upper(placa), '[^A-Z0-9]', '', 'g');

CREATE TABLE IF NOT EXISTS arauto.unidades (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    bloco VARCHAR(3),
    apartamento VARCHAR(4),
    casa VARCHAR(4),
    chave VARCHAR(12) NOT NULL,
    ramal VARCHAR(6) NOT NULL,
    vagas TEXT[] NOT NULL DEFAULT '{}',
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT unidades_chave_unica UNIQUE (chave),
    CONSTRAINT unidades_ramal_unico UNIQUE (ramal),
    CONSTRAINT unidades_ramal_preenchido CHECK (char_length(trim(ramal)) > 0),
    CONSTRAINT unidades_apartamento_ou_casa CHECK ((bloco IS NULL) = (apartamento IS NULL) AND (bloco IS NULL) <> (casa IS NULL))
);

CREATE TABLE IF NOT EXISTS arauto.moradores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ordem BIGINT GENERATED ALWAYS AS IDENTITY,
    id_unidade UUID NOT NULL,
    nome VARCHAR(80) NOT NULL,
    nome_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_nome(nome)) STORED,
    telefone VARCHAR(15),
    titular BOOLEAN NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT moradores_nome_preenchido CHECK (char_length(trim(nome)) > 0),
    CONSTRAINT moradores_nome_unico_na_unidade UNIQUE (id_unidade, nome_busca),
    CONSTRAINT moradores_unidade_fk FOREIGN KEY (id_unidade) REFERENCES arauto.unidades (id)
);

CREATE UNIQUE INDEX IF NOT EXISTS moradores_um_titular_idx ON arauto.moradores (id_unidade) WHERE titular;

CREATE TABLE IF NOT EXISTS arauto.veiculos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ordem BIGINT GENERATED ALWAYS AS IDENTITY,
    id_unidade UUID NOT NULL,
    placa VARCHAR(8) NOT NULL,
    placa_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_placa(placa)) STORED,
    modelo VARCHAR(40) NOT NULL,
    cor VARCHAR(80) NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT veiculos_placa_unica UNIQUE (placa_busca),
    CONSTRAINT veiculos_placa_preenchida CHECK (char_length(placa_busca) > 0),
    CONSTRAINT veiculos_unidade_fk FOREIGN KEY (id_unidade) REFERENCES arauto.unidades (id)
);

CREATE INDEX IF NOT EXISTS veiculos_unidade_idx ON arauto.veiculos (id_unidade);

CREATE TABLE IF NOT EXISTS arauto.pessoas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(80) NOT NULL,
    nome_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_nome(nome)) STORED,
    tipo VARCHAR(10) NOT NULL,
    empresa VARCHAR(80),
    documento VARCHAR(18),
    placa VARCHAR(8),
    placa_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_placa(placa)) STORED,
    id_unidade UUID,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT pessoas_nome_unico UNIQUE (nome_busca),
    CONSTRAINT pessoas_nome_preenchido CHECK (char_length(trim(nome)) > 0),
    CONSTRAINT pessoas_tipo_check CHECK (tipo IN ('VISITANTE', 'ENTREGADOR')),
    CONSTRAINT pessoas_unidade_fk FOREIGN KEY (id_unidade) REFERENCES arauto.unidades (id)
);

CREATE TABLE IF NOT EXISTS arauto.autorizacoes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(80) NOT NULL,
    nome_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_nome(nome)) STORED,
    placa VARCHAR(8),
    placa_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_placa(placa)) STORED,
    id_unidade UUID NOT NULL,
    tipo_validade VARCHAR(14) NOT NULL,
    dia DATE,
    inicio DATE,
    fim DATE,
    dias_da_semana INTEGER[],
    quem_pediu VARCHAR(80) NOT NULL,
    id_registrada_por UUID NOT NULL,
    id_alterada_por UUID,
    alterada_em TIMESTAMPTZ,
    id_cancelada_por UUID,
    cancelada_em TIMESTAMPTZ,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT autorizacoes_nome_preenchido CHECK (char_length(trim(nome)) > 0),
    CONSTRAINT autorizacoes_validade_check CHECK (
        (tipo_validade = 'UM_DIA' AND dia IS NOT NULL AND inicio IS NULL AND fim IS NULL AND dias_da_semana IS NULL)
        OR (tipo_validade = 'PERIODO' AND dia IS NULL AND inicio IS NOT NULL AND fim >= inicio AND fim IS NOT NULL AND dias_da_semana IS NULL)
        OR (tipo_validade = 'DIAS_DA_SEMANA' AND dia IS NULL AND inicio IS NULL AND fim IS NULL AND dias_da_semana IS NOT NULL
            AND cardinality(dias_da_semana) > 0 AND dias_da_semana <@ ARRAY[0, 1, 2, 3, 4, 5, 6])),
    CONSTRAINT autorizacoes_alteracao_completa CHECK ((id_alterada_por IS NULL) = (alterada_em IS NULL)),
    CONSTRAINT autorizacoes_cancelamento_completo CHECK ((id_cancelada_por IS NULL) = (cancelada_em IS NULL)),
    CONSTRAINT autorizacoes_unidade_fk FOREIGN KEY (id_unidade) REFERENCES arauto.unidades (id),
    CONSTRAINT autorizacoes_registrada_por_fk FOREIGN KEY (id_registrada_por) REFERENCES arauto.usuarios (id),
    CONSTRAINT autorizacoes_alterada_por_fk FOREIGN KEY (id_alterada_por) REFERENCES arauto.usuarios (id),
    CONSTRAINT autorizacoes_cancelada_por_fk FOREIGN KEY (id_cancelada_por) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS autorizacoes_unidade_idx ON arauto.autorizacoes (id_unidade);
CREATE INDEX IF NOT EXISTS autorizacoes_nome_busca_idx ON arauto.autorizacoes (nome_busca);
CREATE INDEX IF NOT EXISTS autorizacoes_nao_canceladas_idx ON arauto.autorizacoes (data_criacao DESC) WHERE cancelada_em IS NULL;

CREATE TABLE IF NOT EXISTS arauto.bloqueios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(80),
    nome_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_nome(nome)) STORED,
    placa VARCHAR(8),
    placa_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_placa(placa)) STORED,
    motivo VARCHAR(255) NOT NULL,
    id_bloqueado_por UUID NOT NULL,
    cargo_de_quem_bloqueou VARCHAR(20) NOT NULL,
    id_desbloqueado_por UUID,
    desbloqueado_em TIMESTAMPTZ,
    motivo_do_desbloqueio VARCHAR(200),
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT bloqueios_nome_ou_placa CHECK (char_length(trim(nome)) > 0 OR char_length(placa_busca) > 0),
    CONSTRAINT bloqueios_desbloqueio_completo CHECK ((id_desbloqueado_por IS NULL) = (desbloqueado_em IS NULL)),
    CONSTRAINT bloqueios_bloqueado_por_fk FOREIGN KEY (id_bloqueado_por) REFERENCES arauto.usuarios (id),
    CONSTRAINT bloqueios_desbloqueado_por_fk FOREIGN KEY (id_desbloqueado_por) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS bloqueios_que_valem_idx ON arauto.bloqueios (data_criacao DESC) WHERE desbloqueado_em IS NULL;

CREATE TABLE IF NOT EXISTS arauto.entradas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(80) NOT NULL,
    nome_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_nome(nome)) STORED,
    tipo VARCHAR(10) NOT NULL,
    empresa VARCHAR(80),
    placa VARCHAR(8),
    placa_busca TEXT GENERATED ALWAYS AS (arauto.normalizar_placa(placa)) STORED,
    id_unidade UUID,
    situacao VARCHAR(10) NOT NULL,
    liberado_por VARCHAR(80),
    id_autorizacao UUID,
    tipo_validade VARCHAR(14),
    dia DATE,
    inicio DATE,
    fim DATE,
    dias_da_semana INTEGER[],
    id_porteiro UUID NOT NULL,
    motivo VARCHAR(200),
    id_anulada_por UUID,
    anulada_em TIMESTAMPTZ,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT entradas_nome_preenchido CHECK (char_length(trim(nome)) > 0),
    CONSTRAINT entradas_tipo_check CHECK (tipo IN ('VISITANTE', 'ENTREGADOR')),
    CONSTRAINT entradas_situacao_check CHECK (situacao IN ('REGISTRADA', 'NEGADA', 'ANULADA')),
    CONSTRAINT entradas_unidade_menos_na_negada CHECK (situacao = 'NEGADA' OR id_unidade IS NOT NULL),
    CONSTRAINT entradas_validade_da_autorizacao CHECK ((id_autorizacao IS NULL) = (tipo_validade IS NULL)),
    CONSTRAINT entradas_anulacao_completa CHECK ((situacao = 'ANULADA') = (anulada_em IS NOT NULL) AND (id_anulada_por IS NULL) = (anulada_em IS NULL)),
    CONSTRAINT entradas_unidade_fk FOREIGN KEY (id_unidade) REFERENCES arauto.unidades (id),
    CONSTRAINT entradas_autorizacao_fk FOREIGN KEY (id_autorizacao) REFERENCES arauto.autorizacoes (id),
    CONSTRAINT entradas_porteiro_fk FOREIGN KEY (id_porteiro) REFERENCES arauto.usuarios (id),
    CONSTRAINT entradas_anulada_por_fk FOREIGN KEY (id_anulada_por) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS entradas_data_criacao_idx ON arauto.entradas (data_criacao DESC);
CREATE INDEX IF NOT EXISTS entradas_unidade_idx ON arauto.entradas (id_unidade, data_criacao DESC);
CREATE INDEX IF NOT EXISTS entradas_nome_busca_idx ON arauto.entradas (nome_busca, data_criacao DESC);
CREATE INDEX IF NOT EXISTS entradas_autorizacao_idx ON arauto.entradas (id_autorizacao) WHERE id_autorizacao IS NOT NULL;

CREATE TABLE IF NOT EXISTS arauto.encomendas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_unidade UUID NOT NULL,
    destinatario VARCHAR(80) NOT NULL,
    volumes SMALLINT NOT NULL,
    descricao VARCHAR(60),
    transportadora VARCHAR(80),
    id_recebida_por UUID NOT NULL,
    retirada_por VARCHAR(80),
    retirada_em TIMESTAMPTZ,
    id_entregue_por UUID,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT encomendas_destinatario_preenchido CHECK (char_length(trim(destinatario)) > 0),
    CONSTRAINT encomendas_volumes_check CHECK (volumes BETWEEN 1 AND 99),
    CONSTRAINT encomendas_retirada_completa CHECK (num_nonnulls(retirada_por, retirada_em, id_entregue_por) IN (0, 3)),
    CONSTRAINT encomendas_unidade_fk FOREIGN KEY (id_unidade) REFERENCES arauto.unidades (id),
    CONSTRAINT encomendas_recebida_por_fk FOREIGN KEY (id_recebida_por) REFERENCES arauto.usuarios (id),
    CONSTRAINT encomendas_entregue_por_fk FOREIGN KEY (id_entregue_por) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS encomendas_unidade_idx ON arauto.encomendas (id_unidade);
CREATE INDEX IF NOT EXISTS encomendas_data_criacao_idx ON arauto.encomendas (data_criacao);
CREATE INDEX IF NOT EXISTS encomendas_retirada_em_idx ON arauto.encomendas (retirada_em DESC) WHERE retirada_em IS NOT NULL;
CREATE INDEX IF NOT EXISTS encomendas_pendentes_idx ON arauto.encomendas (data_criacao) WHERE retirada_em IS NULL;

CREATE TABLE IF NOT EXISTS arauto.recados (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    categoria VARCHAR(10) NOT NULL,
    texto VARCHAR(200) NOT NULL,
    id_autor UUID NOT NULL,
    id_resolvido_por UUID,
    resolvido_em TIMESTAMPTZ,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT recados_texto_preenchido CHECK (char_length(trim(texto)) > 0),
    CONSTRAINT recados_categoria_check CHECK (categoria IN ('SEGURANCA', 'MANUTENCAO', 'ENCOMENDA', 'OUTRA')),
    CONSTRAINT recados_resolucao_completa CHECK ((id_resolvido_por IS NULL) = (resolvido_em IS NULL)),
    CONSTRAINT recados_autor_fk FOREIGN KEY (id_autor) REFERENCES arauto.usuarios (id),
    CONSTRAINT recados_resolvido_por_fk FOREIGN KEY (id_resolvido_por) REFERENCES arauto.usuarios (id)
);

CREATE INDEX IF NOT EXISTS recados_em_aberto_idx ON arauto.recados (data_criacao DESC) WHERE resolvido_em IS NULL;

CREATE TABLE IF NOT EXISTS arauto.leituras_de_recados (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_recado UUID NOT NULL,
    id_usuario UUID NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_atualizacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT leituras_de_recados_uma_por_pessoa UNIQUE (id_recado, id_usuario),
    CONSTRAINT leituras_de_recados_recado_fk FOREIGN KEY (id_recado) REFERENCES arauto.recados (id),
    CONSTRAINT leituras_de_recados_usuario_fk FOREIGN KEY (id_usuario) REFERENCES arauto.usuarios (id)
);
