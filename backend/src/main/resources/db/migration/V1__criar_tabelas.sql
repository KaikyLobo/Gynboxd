-- Gynboxd - V1: tabelas do núcleo (MySQL 8)
-- Modelo: usuario, local, categoria, evento, registro, atividade

CREATE TABLE usuario (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(100) NOT NULL,
    usuario    VARCHAR(50)  NOT NULL,
    avatar_url VARCHAR(255) NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_usuario UNIQUE (usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE local (
    id     BIGINT       NOT NULL AUTO_INCREMENT,
    nome   VARCHAR(150) NOT NULL,
    bairro VARCHAR(100) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    CONSTRAINT pk_local PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categoria (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    slug VARCHAR(30) NOT NULL,
    nome VARCHAR(50) NOT NULL,
    CONSTRAINT pk_categoria PRIMARY KEY (id),
    CONSTRAINT uk_categoria_slug UNIQUE (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE evento (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nome         VARCHAR(150) NOT NULL,
    ano          INT          NOT NULL,
    data_inicio  DATE         NULL,
    serie        VARCHAR(150) NULL,
    tags         JSON         NULL,
    local_id     BIGINT       NOT NULL,
    categoria_id BIGINT       NOT NULL,
    imagem_url   VARCHAR(255) NULL,
    descricao    TEXT         NULL,
    CONSTRAINT pk_evento PRIMARY KEY (id),
    CONSTRAINT fk_evento_local FOREIGN KEY (local_id) REFERENCES local (id),
    CONSTRAINT fk_evento_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
    CONSTRAINT uk_evento_serie_ano UNIQUE (serie, ano),
    CONSTRAINT ck_evento_serie CHECK (serie IS NULL OR data_inicio IS NOT NULL),
    CONSTRAINT ck_evento_ano CHECK (data_inicio IS NULL OR ano = YEAR(data_inicio))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE registro (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id  BIGINT       NOT NULL,
    evento_id   BIGINT       NOT NULL,
    data_visita DATE         NOT NULL,
    nota        DECIMAL(2,1) NULL,
    critica     TEXT         NULL,
    criado_em   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_registro PRIMARY KEY (id),
    CONSTRAINT fk_registro_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_registro_evento FOREIGN KEY (evento_id) REFERENCES evento (id),
    CONSTRAINT ck_registro_nota CHECK (nota IS NULL OR (nota BETWEEN 0.5 AND 5 AND MOD(nota * 10, 5) = 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_registro_data_evento   ON registro (data_visita, evento_id);  -- "em alta essa semana"
CREATE INDEX idx_registro_evento_criado ON registro (evento_id, criado_em);    -- críticas recentes
CREATE INDEX idx_registro_usuario_data  ON registro (usuario_id, data_visita); -- diário do usuário


CREATE TABLE atividade (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    tipo        VARCHAR(30)  NOT NULL,
    usuario_id  BIGINT       NOT NULL,
    evento_id   BIGINT       NOT NULL,
    registro_id BIGINT       NULL,
    item_citado VARCHAR(150) NULL,
    criado_em   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_atividade PRIMARY KEY (id),
    CONSTRAINT fk_atividade_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_atividade_evento FOREIGN KEY (evento_id) REFERENCES evento (id),
    CONSTRAINT fk_atividade_registro FOREIGN KEY (registro_id) REFERENCES registro (id),
    CONSTRAINT ck_atividade_tipo CHECK (tipo IN ('avaliou', 'adicionou_lista', 'curtiu')),
    CONSTRAINT ck_atividade_item CHECK (tipo = 'avaliou' OR item_citado IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_atividade_criado ON atividade (criado_em);
