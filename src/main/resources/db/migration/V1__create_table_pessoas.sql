CREATE TABLE IF NOT EXISTS pessoas (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(150)        NOT NULL,
    cpf              VARCHAR(11)         NOT NULL UNIQUE,
    email            VARCHAR(200)        NOT NULL,
    telefone         VARCHAR(20),
    data_nascimento  DATE,
    logradouro       VARCHAR(200),
    numero           VARCHAR(10),
    bairro           VARCHAR(100),
    cidade           VARCHAR(100),
    estado           VARCHAR(2),
    cep              VARCHAR(8),
    criado_em        TIMESTAMP           NOT NULL,
    atualizado_em    TIMESTAMP
);