# tarifa-agua-api

API Spring Boot (Java 21, Maven, PostgreSQL) para o desafio **API de Tabela Tarifária de Água**.

## Subindo com Docker Compose (API + Postgres)

```bash
docker compose up --build
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
  
Observação: o `docker-compose.yml` usa PostgreSQL 15 (compatível com a versão do Flyway do projeto).

## Rodando local (sem Docker)

1) Suba um PostgreSQL e crie o banco `tarifas` (ou ajuste variáveis).
2) Rode a aplicação:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/tarifas \
SPRING_DATASOURCE_USERNAME=tarifas \
SPRING_DATASOURCE_PASSWORD=tarifas \
mvn spring-boot:run
```

As migrations rodam via Flyway (`src/main/resources/db/migration`).

Ao iniciar a aplicação em um banco vazio, o Flyway aplica também um seed inicial (`V2__seed.sql`) com:
- 1 tabela tarifária vigente (`Tabela Seed 2026`)
- 4 categorias (`COMERCIAL`, `INDUSTRIAL`, `PARTICULAR`, `PUBLICO`)
- 4 faixas por categoria (`0-10`, `11-20`, `21-30`, `31-99999`)

Em seguida, a migration `V3__corrigir_vigencia_unica.sql` garante consistência de vigência:
- mantém apenas 1 tabela vigente (a mais recente entre as vigentes ativas)
- cria índice único parcial para impedir múltiplas tabelas vigentes simultâneas no futuro

## Testes (unit + integração)

Os testes de integração usam **Testcontainers** (requer Docker local).

Testes unitários:

```bash
mvn test
```

Testes de integração:

```bash
mvn -Dtest=*IT test
```

Executar unitários + integração (sequencial):

```bash
mvn test && mvn -Dtest=*IT test
```

## Endpoints

- `POST /api/tabelas-tarifarias` cria uma tabela completa (todas as categorias e suas faixas).
- `GET /api/tabelas-tarifarias` lista todas as tabelas com categorias+faixas.
- `GET /api/tabelas-tarifarias?categoria=INDUSTRIAL` lista todas as tabelas filtrando por categoria.
- `DELETE /api/tabelas-tarifarias/{id}` exclusão lógica (seta `deleted_at` e `vigente=false`).
- `POST /api/calculos` calcula progressivamente por faixas (tabela vigente e não deletada).

### Exemplos de curl

Criar tabela (exemplo mínimo com faixas progressivas):

```bash
curl -X POST http://localhost:8080/api/tabelas-tarifarias \
  -H 'Content-Type: application/json' \
  -d '{
    "nome": "Tabela 2026",
    "categorias": [
      { "categoria": "COMERCIAL",  "faixas": [ { "inicio": 0, "fim": 10, "valorUnitario": 1.00 }, { "inicio": 11, "fim": 20, "valorUnitario": 2.00 }, { "inicio": 21, "fim": 30, "valorUnitario": 2.00 }, { "inicio": 31, "fim": 99999, "valorUnitario": 2.00 } ] },
      { "categoria": "INDUSTRIAL", "faixas": [ { "inicio": 0, "fim": 10, "valorUnitario": 1.00 }, { "inicio": 11, "fim": 20, "valorUnitario": 2.00 }, { "inicio": 21, "fim": 30, "valorUnitario": 2.00 }, { "inicio": 31, "fim": 99999, "valorUnitario": 2.00 } ] },
      { "categoria": "PARTICULAR", "faixas": [ { "inicio": 0, "fim": 10, "valorUnitario": 1.00 }, { "inicio": 11, "fim": 20, "valorUnitario": 2.00 }, { "inicio": 21, "fim": 30, "valorUnitario": 2.00 }, { "inicio": 31, "fim": 99999, "valorUnitario": 2.00 } ] },
      { "categoria": "PÚBLICO",    "faixas": [ { "inicio": 0, "fim": 10, "valorUnitario": 1.00 }, { "inicio": 11, "fim": 20, "valorUnitario": 2.00 }, { "inicio": 21, "fim": 30, "valorUnitario": 2.00 }, { "inicio": 31, "fim": 99999, "valorUnitario": 2.00 } ] }
    ]
  }'
```

Listar tabelas:

```bash
curl http://localhost:8080/api/tabelas-tarifarias
```

Listar tabelas por categoria:

```bash
curl http://localhost:8080/api/tabelas-tarifarias?categoria=INDUSTRIAL
```

Calcular:

```bash
curl -X POST http://localhost:8080/api/calculos \
  -H 'Content-Type: application/json' \
  -d '{ "categoria": "INDUSTRIAL", "consumo": 18 }'
```

Exemplo de resposta do cálculo:

```json
{
  "categoria": "INDUSTRIAL",
  "consumoTotal": 18,
  "valorTotal": 26.00,
  "detalhamento": [
    { "faixa": { "inicio": 0, "fim": 10 }, "m3Cobrados": 10, "valorUnitario": 1.00, "subtotal": 10.00 },
    { "faixa": { "inicio": 11, "fim": 20 }, "m3Cobrados": 8, "valorUnitario": 2.00, "subtotal": 16.00 }
  ]
}
```

Exclusão lógica:

```bash
curl -X DELETE http://localhost:8080/api/tabelas-tarifarias/1
```

## Observação importante

O cálculo usa as faixas persistidas no banco (tabela **vigente** e **não deletada**). Alterar valores/intervalos no banco (via migrations ou inserts) afeta o resultado do cálculo sem precisar mudar código.
