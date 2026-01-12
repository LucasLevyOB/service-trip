CREATE TYPE alerta_tipo AS ENUM (
    'ATRASO',
    'INFO',
    'ERRO'
);

CREATE TABLE alertas (
    id UUID PRIMARY KEY,
    id_visita UUID NOT NULL, -- Referencia logica ao Trip Service
    texto TEXT NOT NULL,
    tipo alerta_tipo NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_alertas_tipo ON alertas(tipo);
