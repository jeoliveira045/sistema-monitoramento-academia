CREATE TABLE IF NOT EXISTS token_revogado (
    jti       VARCHAR(36) PRIMARY KEY,
    expira_em TIMESTAMP   NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_token_revogado_expira_em ON token_revogado (expira_em);
