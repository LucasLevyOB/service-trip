CREATE TABLE viagem (
    id UUID PRIMARY KEY,
    id_rota UUID NOT NULL, -- Referencia logica ao Route Service
    veiculo_ref VARCHAR(255),
    tempo_real_total INTEGER,
    data_inicio TIMESTAMP,
    data_fim TIMESTAMP
);

CREATE TABLE visitas (
    id UUID PRIMARY KEY,
    id_viagem UUID NOT NULL,
    id_rota_waypoint UUID NOT NULL, -- Referencia logica ao Route Service
    eta_real TIMESTAMP,
    alerta_atraso_enviado BOOLEAN DEFAULT FALSE,
    data_criacao TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_visita_viagem
        FOREIGN KEY (id_viagem)
        REFERENCES viagem(id)
);

CREATE INDEX idx_visitas_viagem ON visitas(id_viagem);
