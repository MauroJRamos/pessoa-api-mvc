-- Senha: admin123
INSERT INTO usuarios (nome, email, senha, role, ativo, criado_em)
VALUES ('Administrador', 'admin@email.com',
        '$2a$10$Ewr610NaIiYuRl9PBAYhGu84URrhCqws72ZwunIPFmJlihEZgoN4K',
        'ROLE_ADMIN', true, NOW());

-- Senha: user123
INSERT INTO usuarios (nome, email, senha, role, ativo, criado_em)
VALUES ('Usuario Padrao', 'user@email.com',
        '$2a$10$bbNbfwoIsBO3B/nNIpiMbuHfUb6fl6fzLwXJgfj4mAWZ.94F01vp2',
        'ROLE_USER', true, NOW());