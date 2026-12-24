CREATE TABLE utilizadores (
    id              BIGSERIAL PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    email           VARCHAR(160) NOT NULL,
    departamento    VARCHAR(120) NOT NULL,
    papel           VARCHAR(20)  NOT NULL,
    palavra_passe_hash VARCHAR(255) NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_utilizadores_email UNIQUE (email),
    CONSTRAINT ck_utilizadores_papel CHECK (papel IN ('SOLICITANTE', 'TECNICO', 'AJUDANTE'))
);

CREATE TABLE equipamentos (
    id                 BIGSERIAL PRIMARY KEY,
    codigo             VARCHAR(30)  NOT NULL,
    nome               VARCHAR(160) NOT NULL,
    tipo               VARCHAR(80),
    categoria          VARCHAR(80),
    marca              VARCHAR(80),
    numero_serie       VARCHAR(120),
    estado_conservacao VARCHAR(60),
    observacoes        TEXT,
    localizacao        VARCHAR(160),
    data_aquisicao     VARCHAR(30),
    fornecedor         VARCHAR(120),
    imagem_uri         TEXT,
    quantidade         INTEGER      NOT NULL DEFAULT 1,
    CONSTRAINT uk_equipamentos_codigo UNIQUE (codigo),
    CONSTRAINT ck_equipamentos_quantidade CHECK (quantidade >= 0)
);

CREATE TABLE locais (
    id        BIGSERIAL PRIMARY KEY,
    nome      VARCHAR(120) NOT NULL,
    tipo      VARCHAR(20)  NOT NULL,
    detalhes  TEXT,
    criador   VARCHAR(120),
    CONSTRAINT uk_locais_nome UNIQUE (nome)
);

CREATE TABLE pedidos_emprestimo (
    id                   BIGSERIAL PRIMARY KEY,
    codigo               VARCHAR(30)  NOT NULL,
    nome_requerente      VARCHAR(120) NOT NULL,
    email_requerente     VARCHAR(160) NOT NULL,
    departamento         VARCHAR(120),
    nome_tecnico         VARCHAR(120),
    criado_em            TIMESTAMP    NOT NULL,
    prazo_devolucao      TIMESTAMP,
    estado               VARCHAR(20)  NOT NULL,
    atrasada             BOOLEAN      NOT NULL DEFAULT FALSE,
    devolvido_em         TIMESTAMP,
    recebido_por         VARCHAR(120),
    nota_local           VARCHAR(160),
    levantado_em         TIMESTAMP,
    codigo_repasse       VARCHAR(30),
    nome_destino_repasse VARCHAR(120),
    email_destino_repasse VARCHAR(160),
    repassado_em         TIMESTAMP,
    modo_repasse         VARCHAR(20),
    CONSTRAINT uk_pedidos_codigo UNIQUE (codigo),
    CONSTRAINT uk_pedidos_codigo_repasse UNIQUE (codigo_repasse),
    CONSTRAINT ck_pedidos_estado CHECK (estado IN ('PENDENTE', 'DEVOLVIDO', 'REPASSADO', 'ARQUIVADO'))
);

CREATE TABLE itens_pedido (
    id                 BIGSERIAL PRIMARY KEY,
    pedido_id          BIGINT NOT NULL REFERENCES pedidos_emprestimo(id) ON DELETE CASCADE,
    equipamento_id     BIGINT NOT NULL REFERENCES equipamentos(id),
    tipo_problema      VARCHAR(120),
    descricao_problema TEXT,
    CONSTRAINT uk_itens_pedido UNIQUE (pedido_id, equipamento_id)
);

CREATE TABLE eventos_pedido (
    id        BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT       NOT NULL REFERENCES pedidos_emprestimo(id) ON DELETE CASCADE,
    descricao VARCHAR(500) NOT NULL,
    criado_em TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE sessoes_token (
    id           BIGSERIAL PRIMARY KEY,
    utilizador_id BIGINT      NOT NULL REFERENCES utilizadores(id) ON DELETE CASCADE,
    token_hash   VARCHAR(128) NOT NULL,
    expira_em    TIMESTAMP    NOT NULL,
    revogado     BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em    TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_sessoes_token_hash UNIQUE (token_hash)
);

CREATE TABLE notificacoes (
    id            BIGSERIAL PRIMARY KEY,
    utilizador_id BIGINT REFERENCES utilizadores(id) ON DELETE CASCADE,
    mensagem      VARCHAR(500) NOT NULL,
    lida          BOOLEAN      NOT NULL DEFAULT FALSE,
    criada_em     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pedidos_email_requerente ON pedidos_emprestimo(email_requerente);
CREATE INDEX idx_pedidos_email_destino_repasse ON pedidos_emprestimo(email_destino_repasse);
CREATE INDEX idx_pedidos_estado ON pedidos_emprestimo(estado);
CREATE INDEX idx_notificacoes_utilizador ON notificacoes(utilizador_id);
CREATE INDEX idx_sessoes_utilizador ON sessoes_token(utilizador_id);
