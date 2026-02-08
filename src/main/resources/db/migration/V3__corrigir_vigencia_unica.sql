WITH vigentes AS (
    SELECT id,
           ROW_NUMBER() OVER (ORDER BY created_at DESC, id DESC) AS rn
    FROM tabela_tarifaria
    WHERE vigente = TRUE
      AND deleted_at IS NULL
)
UPDATE tabela_tarifaria t
SET vigente = CASE WHEN v.rn = 1 THEN TRUE ELSE FALSE END
FROM vigentes v
WHERE t.id = v.id;

CREATE UNIQUE INDEX IF NOT EXISTS uq_tabela_tarifaria_vigente_unica
    ON tabela_tarifaria ((vigente))
    WHERE vigente = TRUE
      AND deleted_at IS NULL;
