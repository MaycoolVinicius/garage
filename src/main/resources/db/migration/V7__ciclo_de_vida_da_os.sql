ALTER TABLE ordem_servico
    ADD COLUMN status              VARCHAR(12) NOT NULL DEFAULT 'ABERTA',
    ADD COLUMN data_encerramento   TIMESTAMP,
    ADD COLUMN a_prazo             BOOLEAN     NOT NULL DEFAULT FALSE,
    ADD COLUMN data_vencimento     DATE,
    ADD COLUMN forma_pagamento     VARCHAR(12),
    ADD COLUMN taxa_percentual     NUMERIC(5,2),
    ADD COLUMN taxa_valor          NUMERIC(12,2),
    ADD COLUMN data_recebimento    DATE,
    ADD COLUMN motivo_cancelamento VARCHAR(300);

ALTER TABLE ordem_servico
    ADD CONSTRAINT ck_os_status
        CHECK (status IN ('ABERTA', 'ENCERRADA', 'CANCELADA')),
    ADD CONSTRAINT ck_os_cancelada_tem_motivo
        CHECK (status <> 'CANCELADA' OR motivo_cancelamento IS NOT NULL);

CREATE TABLE os_historico_status (
    id                BIGSERIAL PRIMARY KEY,
    ordem_servico_id  BIGINT      NOT NULL REFERENCES ordem_servico (id),
    status_anterior   VARCHAR(12),
    status_novo       VARCHAR(12) NOT NULL,
    motivo            VARCHAR(300),
    em                TIMESTAMP   NOT NULL DEFAULT now()
);
CREATE INDEX ix_os_historico_os ON os_historico_status (ordem_servico_id);