# 1. Indice

- [1. Indice](#1-indice)
- [2. Autenticacao e autorizacao](#2-autenticacao-e-autorizacao)
- [3. Dados sensiveis](#3-dados-sensiveis)
- [4. Criptografia e protecao](#4-criptografia-e-protecao)
- [5. Auditoria e rastreabilidade](#5-auditoria-e-rastreabilidade)
- [6. Compliance](#6-compliance)

## 2. Autenticacao e autorizacao

- Nao ha autenticacao ou autorizacao no escopo atual.
- Recomendacao: JWT Bearer caso o requisito evolua. ⚠️ Assumido

## 3. Dados sensiveis

- CPF armazenado em banco para validacao e auditoria.
- Recomendacao: mascarar CPF em logs e respostas futuras. ⚠️ Assumido

## 4. Criptografia e protecao

- TLS deve ser aplicado no gateway/ingress. ⚠️ Assumido
- Nenhuma criptografia em repouso configurada no codigo.

## 5. Auditoria e rastreabilidade

- Header `X-Request-Id` gerado por requisicao e retornado ao cliente.
- Logs devem incluir o `traceId` via MDC.

## 6. Compliance

- ⚠️ Assumido: adequacao a LGPD depende de politicas organizacionais.
