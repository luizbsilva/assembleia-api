## 1. Indice

- [1. Indice](#1-indice)
- [2. Bancos de dados](#2-bancos-de-dados)
- [3. Entidades e tabelas](#3-entidades-e-tabelas)
- [4. Relacionamentos](#4-relacionamentos)
- [5. Consistencia](#5-consistencia)
- [6. Migracoes e versionamento](#6-migracoes-e-versionamento)
- [7. Retencao e LGPD](#7-retencao-e-lgpd)

## 2. Bancos de dados

- Oracle como banco principal.

## 3. Entidades e tabelas

| Entidade      | Tabela           | Campos principais                                 | Evidencia |
| ------------- | ---------------- | ------------------------------------------------- | --------- |
| Pauta         | `pauta`          | id, titulo, descricao, criada_em                  |           |
| SessaoVotacao | `sessao_votacao` | id, pauta_id, aberta_em, encerra_em, encerrada_em |           |
| Voto          | `voto`           | id, pauta_id, associado_id, cpf, valor, criado_em |           |

## 4. Relacionamentos

- `pauta` 1:1 `sessao_votacao` por `pauta_id`.
- `pauta` 1:N `voto` por `pauta_id`.

## 5. Consistencia

- Consistencia transacional via JPA e transacoes locais.
- Sem distribuicao de transacoes entre Kafka e banco.

## 6. Migracoes e versionamento

- Flyway com scripts em `src/main/resources/db/migration`.
- Script inicial: `V1__create_schema.sql`.

## 7. Retencao e LGPD

- ⚠️ Assumido: politicas de retencao e LGPD devem ser definidas por governanca.
