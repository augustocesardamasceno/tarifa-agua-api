CREATE TABLE tabela_tarifaria (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    vigente BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TABLE categoria_tarifaria (
    id BIGSERIAL PRIMARY KEY,
    tabela_tarifaria_id BIGINT NOT NULL REFERENCES tabela_tarifaria(id),
    categoria VARCHAR(20) NOT NULL,
    CONSTRAINT uq_categoria_tabela UNIQUE (tabela_tarifaria_id, categoria)
);

CREATE INDEX idx_categoria_tabela ON categoria_tarifaria (tabela_tarifaria_id, categoria);

CREATE TABLE faixa_consumo (
    id BIGSERIAL PRIMARY KEY,
    categoria_tarifaria_id BIGINT NOT NULL REFERENCES categoria_tarifaria(id),
    inicio INTEGER NOT NULL,
    fim INTEGER NOT NULL,
    valor_unitario NUMERIC(12,2) NOT NULL
);

CREATE INDEX idx_faixa_intervalo ON faixa_consumo (categoria_tarifaria_id, inicio, fim);

