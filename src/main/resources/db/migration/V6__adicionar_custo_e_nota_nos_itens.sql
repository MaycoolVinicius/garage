ALTER TABLE item_servico
    ADD COLUMN codigo         VARCHAR(40),
    ADD COLUMN custo_unitario NUMERIC(12,2),
    ADD COLUMN numero_nota    VARCHAR(30);

UPDATE item_servico SET custo_unitario = valor_unitario WHERE tipo = 'PECA';

ALTER TABLE item_servico
    ADD CONSTRAINT ck_item_campos_conforme_tipo CHECK (
        (tipo = 'PECA' AND custo_unitario IS NOT NULL)
        OR (tipo = 'SERVICO' AND custo_unitario IS NULL
            AND codigo IS NULL AND numero_nota IS NULL)
    );