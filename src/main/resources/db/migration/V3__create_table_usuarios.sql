CREATE TABLE usuarios (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(150)  NOT NULL,
    email            VARCHAR(200)  NOT NULL UNIQUE,
    senha            VARCHAR(255)  NOT NULL,
    role             VARCHAR(20)   NOT NULL DEFAULT 'ROLE_USER',
    ativo            BOOLEAN       NOT NULL DEFAULT TRUE,
    criado_em        TIMESTAMP     NOT NULL
);