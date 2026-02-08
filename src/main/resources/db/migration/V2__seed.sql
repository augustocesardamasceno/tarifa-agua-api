WITH tabela AS (
    INSERT INTO tabela_tarifaria (nome, vigente, created_at, deleted_at)
    VALUES ('Tabela Seed 2026', TRUE, NOW(), NULL)
    RETURNING id
),
categorias AS (
    INSERT INTO categoria_tarifaria (tabela_tarifaria_id, categoria)
    SELECT tabela.id, categoria
    FROM tabela
    CROSS JOIN (
        VALUES ('COMERCIAL'),
               ('INDUSTRIAL'),
               ('PARTICULAR'),
               ('PUBLICO')
    ) AS categorias(categoria)
    RETURNING id
)
INSERT INTO faixa_consumo (categoria_tarifaria_id, inicio, fim, valor_unitario)
SELECT categorias.id, faixa.inicio, faixa.fim, faixa.valor_unitario
FROM categorias
CROSS JOIN (
    VALUES (0, 10, 1.00::NUMERIC(12,2)),
           (11, 20, 2.00::NUMERIC(12,2)),
           (21, 30, 3.00::NUMERIC(12,2)),
           (31, 99999, 4.00::NUMERIC(12,2))
) AS faixa(inicio, fim, valor_unitario);
