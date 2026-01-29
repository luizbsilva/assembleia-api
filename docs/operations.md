# 1. Indice

- [1. Indice](#1-indice)
- [2. Como executar localmente](#2-como-executar-localmente)
- [3. Configuracoes e variaveis de ambiente](#3-configuracoes-e-variaveis-de-ambiente)
- [4. Health checks](#4-health-checks)
- [5. Observabilidade](#5-observabilidade)
- [6. Alertas recomendados](#6-alertas-recomendados)
- [7. Troubleshooting](#7-troubleshooting)
- [8. Estrategia de rollback](#8-estrategia-de-rollback)
- [9. Testes de performance](#9-testes-de-performance)
- [10. Docker Compose](#10-docker-compose)
- [11. Testes de integracao](#11-testes-de-integracao)

## 2. Como executar localmente

1. Subir Oracle e Kafka localmente.
2. Exportar variaveis:
   - `DB_URL`, `DB_USER`, `DB_PASSWORD`
   - `KAFKA_BOOTSTRAP_SERVERS`
3. Executar:
   - `mvn -B -DskipTests=false clean verify`
   - `mvn spring-boot:run`

## 3. Configuracoes e variaveis de ambiente

| Variavel                  | Descricao       | Padrao                                    |
| ------------------------- | --------------- | ----------------------------------------- |
| `SERVER_PORT`             | Porta da API    | 8080                                      |
| `DB_URL`                  | JDBC URL Oracle | `jdbc:oracle:thin:@localhost:1521/XEPDB1` |
| `DB_USER`                 | Usuario Oracle  | `assembleia`                              |
| `DB_PASSWORD`             | Senha Oracle    | `assembleia`                              |
| `KAFKA_BOOTSTRAP_SERVERS` | Brokers Kafka   | `localhost:9092`                          |

## 4. Health checks

- ❓ Nao identificado: endpoint de health (actuator nao configurado).

## 5. Observabilidade

- Logs com `traceId` via `X-Request-Id`.
- ❓ Nao identificado: exportacao de metricas e traces.

## 6. Alertas recomendados

- Falha em conexao com Oracle ou Kafka. ⚠️ Assumido
- Taxa de erro HTTP 5xx acima do limiar. ⚠️ Assumido
- Latencia media acima do esperado. ⚠️ Assumido

## 7. Troubleshooting

- Erros de validacao: ver payload e formato dos campos.
- Falha na validacao de CPF: verificar disponibilidade do servico externo.
- Erros de Kafka: verificar `KAFKA_BOOTSTRAP_SERVERS`.

## 8. Estrategia de rollback

- Rollback via nova migracao Flyway (nao editar scripts antigos).

## 9. Testes de performance

- Plano JMeter em `performance/assembleia-api.jmx`.

## 10. Docker Compose

- Subir Oracle e Kafka:
  - `docker compose up -d`
- Variaveis sugeridas:
  - `DB_URL=jdbc:oracle:thin:@localhost:1521/XEPDB1`
  - `DB_USER=assembleia`
  - `DB_PASSWORD=assembleia`
  - `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`

## 11. Testes de integracao

- Configurar variaveis:
  - `DB_URL`, `DB_USER`, `DB_PASSWORD`, `KAFKA_BOOTSTRAP_SERVERS`
- Executar:
  - `mvn -Dtest=*IntegrationTest test`
