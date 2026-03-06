CREATE TABLE IF NOT EXISTS hospede (
    id UUID PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telefone VARCHAR(11) NOT NULL,
    data_nascimento DATE NOT NULL,
    is_ativo BOOLEAN NOT NULL,
    data_cadastro DATE NOT NULL
);