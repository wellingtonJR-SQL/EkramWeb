-- Tabelas do EKRAM Web. O Spring executa este arquivo ao iniciar; o que já existe não é alterado.

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente  INT          NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(150) NOT NULL,
    cpf         VARCHAR(11)  NOT NULL,
    rg          VARCHAR(20),
    email       VARCHAR(150),
    telefone    VARCHAR(11),
    cep         VARCHAR(8),
    logradouro  VARCHAR(200),
    bairro      VARCHAR(100),
    cidade      VARCHAR(100),
    uf          CHAR(2),
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uq_cpf (cpf)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS fornecedores (
    id_fornecedor INT          NOT NULL AUTO_INCREMENT,
    razao_social  VARCHAR(200) NOT NULL,
    nome_fantasia VARCHAR(200),
    cnpj          VARCHAR(14)  NOT NULL,
    email         VARCHAR(150),
    telefone      VARCHAR(11),
    cep           VARCHAR(8),
    logradouro    VARCHAR(200),
    bairro        VARCHAR(100),
    cidade        VARCHAR(100),
    uf            CHAR(2),
    PRIMARY KEY (id_fornecedor),
    UNIQUE KEY uq_cnpj (cnpj)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS produtos (
    id_produto    INT            NOT NULL AUTO_INCREMENT,
    nome_produto  VARCHAR(200)   NOT NULL,
    fabricante    VARCHAR(150),
    descricao     VARCHAR(300),
    categoria     VARCHAR(100),
    ncm           VARCHAR(10),
    quantidade    INT            NOT NULL DEFAULT 0,
    valor         DECIMAL(15,2)  DEFAULT 0.00,
    peso_bruto    DECIMAL(10,3)  DEFAULT 0.000,
    peso_liquido  DECIMAL(10,3)  DEFAULT 0.000,
    largura       DECIMAL(10,2)  DEFAULT 0.00,
    altura        DECIMAL(10,2)  DEFAULT 0.00,
    observacoes   TEXT,
    id_fornecedor INT,
    PRIMARY KEY (id_produto),
    FOREIGN KEY (id_fornecedor) REFERENCES fornecedores(id_fornecedor)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Nova na Etapa 9: usuários e perfis de acesso. A senha é guardada como hash BCrypt.
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario  INT          NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(100) NOT NULL,
    login       VARCHAR(30)  NOT NULL,
    senha_hash  VARCHAR(100) NOT NULL,
    perfil      VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_login (login)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
