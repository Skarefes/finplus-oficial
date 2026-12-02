CREATE TABLE token_redefinicao (
                                   id          BIGSERIAL PRIMARY KEY,
                                   usuario_id  BIGINT      NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
                                   token_hash  VARCHAR(64) NOT NULL UNIQUE,
                                   expira_em   TIMESTAMP   NOT NULL,
                                   usado       BOOLEAN     NOT NULL DEFAULT FALSE
);