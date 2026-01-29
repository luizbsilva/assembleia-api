# 1. Indice

- [1. Indice](#1-indice)
- [2. Decisoes identificadas](#2-decisoes-identificadas)

## 2. Decisoes identificadas

### 2.1 Persistencia em Oracle

- **Contexto**: requisito explicito do teste tecnico.
- **Decisao**: usar Oracle como banco principal com JPA.
- **Alternativas**: PostgreSQL, MySQL.
- **Consequencias**: necessidade de configurar JDBC Oracle e Flyway. 

### 2.2 Mensageria via Kafka

- **Contexto**: requisito de mensageria e foco em eventos.
- **Decisao**: publicar eventos de voto e encerramento de sessao em Kafka.
- **Alternativas**: RabbitMQ.
- **Consequencias**: dependencia de brokers Kafka. 

### 2.3 Validacao de CPF externa

- **Contexto**: tarefa bonus de integracao externa.
- **Decisao**: validar CPF via servico `user-info.herokuapp.com`.
- **Alternativas**: validacao local ou mock.
- **Consequencias**: tratamento de indisponibilidade do servico externo.
