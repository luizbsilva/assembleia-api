# 1. Indice

- [1. Indice](#1-indice)
- [2. Dividas tecnicas](#2-dividas-tecnicas)
- [3. Melhorias futuras](#3-melhorias-futuras)
- [4. Riscos tecnicos e de negocio](#4-riscos-tecnicos-e-de-negocio)
- [5. Pontos para validacao humana](#5-pontos-para-validacao-humana)

## 2. Dividas tecnicas

- Adicionar actuator para health checks e metricas. ⚠️ Assumido
- Criar testes de integracao com Kafka e Oracle reais. ⚠️ Assumido

## 3. Melhorias futuras

- Autenticacao e autorizacao via JWT. ⚠️ Assumido
- Observabilidade com tracing distribuido. ⚠️ Assumido
- Idempotencia no registro de voto via chave externa. ⚠️ Assumido

## 4. Riscos tecnicos e de negocio

- Instabilidade do servico externo de CPF pode bloquear votos. ⚠️ Assumido
- Alta concorrencia de votos pode exigir ajustes de performance no banco. ⚠️ Assumido

## 5. Pontos para validacao humana

- Politicas de quorum e aprovacao. ❓ Nao identificado
- Retencao e mascaramento de CPF. ❓ Nao identificado
