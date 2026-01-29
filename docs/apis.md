# 1. Indice

- [1. Indice](#1-indice)
- [2. APIs REST](#2-apis-rest)
- [3. Versionamento de API](#3-versionamento-de-api)
- [4. Eventos e mensageria](#4-eventos-e-mensageria)
- [5. Padrao de erros](#5-padrao-de-erros)

## 2. APIs REST

Base path: `/v1`

### 2.1 Pautas

**POST /v1/pautas**

- Descricao: cria uma pauta
- Autenticacao: nao exigida
- Request:

```json
{
  "titulo": "Aprovacao de orcamento 2026",
  "descricao": "Votacao para aprovar o orcamento anual"
}
```

- Response 201:

```json
{
  "data": {
    "id": 1,
    "titulo": "Aprovacao de orcamento 2026",
    "descricao": "Votacao para aprovar o orcamento anual",
    "criadaEm": "2026-01-29T10:15:30Z"
  },
  "links": { "self": "/v1/pautas/1" }
}
```

**GET /v1/pautas**

- Descricao: lista pautas com paginacao
- Parametros: `page`, `size`, `sort`
- Response 200:

```json
{
  "data": [
    {
      "id": 1,
      "titulo": "Pauta 1",
      "descricao": "Desc 1",
      "criadaEm": "2026-01-29T10:15:30Z"
    }
  ],
  "meta": { "total": 1, "limit": 20, "offset": 0 },
  "links": { "self": "/v1/pautas?page=0&size=20" }
}
```

**GET /v1/pautas/{id}**

- Descricao: consulta uma pauta
- Response 200:

```json
{
  "data": {
    "id": 1,
    "titulo": "Pauta 1",
    "descricao": "Desc 1",
    "criadaEm": "2026-01-29T10:15:30Z"
  },
  "links": { "self": "/v1/pautas/1" }
}
```

### 2.2 Sessao de votacao

**POST /v1/pautas/{id}/sessao**

- Descricao: abre sessao de votacao para a pauta
- Request (opcional):

```json
{
  "duracaoMinutos": 5
}
```

- Response 201:

```json
{
  "data": {
    "id": 10,
    "pautaId": 1,
    "abertaEm": "2026-01-29T10:15:30Z",
    "encerraEm": "2026-01-29T10:20:30Z",
    "encerradaEm": null,
    "aberta": true
  },
  "links": { "self": "/v1/pautas/1/sessao" }
}
```

### 2.3 Votos

**POST /v1/pautas/{id}/votos**

- Descricao: registra voto do associado
- Request:

```json
{
  "associadoId": "associado-123",
  "cpf": "12345678901",
  "valor": "SIM"
}
```

- Response 201:

```json
{
  "data": {
    "id": 100,
    "pautaId": 1,
    "associadoId": "associado-123",
    "cpf": "12345678901",
    "valor": "SIM",
    "criadoEm": "2026-01-29T10:16:00Z"
  },
  "links": { "self": "/v1/pautas/1/votos/100" }
}
```

**GET /v1/pautas/{id}/resultado**

- Descricao: retorna contagem de votos
- Response 200:

```json
{
  "data": {
    "pautaId": 1,
    "totalSim": 10,
    "totalNao": 5,
    "total": 15,
    "status": "ENCERRADA"
  },
  "links": { "self": "/v1/pautas/1/resultado" }
}
```

## 3. Versionamento de API

- Versionamento por URL em `/v1`. 

## 4. Eventos e mensageria

| Evento           | Topico                        | Descricao                   | Estrutura                                                 |
| ---------------- | ----------------------------- | --------------------------- | --------------------------------------------------------- |
| Voto registrado  | `assembleia.voto.registrado`  | Emissao apos persistir voto | `{ pautaId, votoId, associadoId, cpf, valor, criadoEm }`  |
| Sessao encerrada | `assembleia.sessao.encerrada` | Emissao ao expirar sessao   | `{ pautaId, sessaoId, abertaEm, encerraEm, encerradaEm }` |

## 5. Padrao de erros

```json
{
  "error": {
    "code": "INVALID_INPUT",
    "message": "Payload invalido",
    "details": [{ "field": "cpf", "issue": "must match \"\\d{11}\"" }],
    "traceId": "req-1234"
  }
}
```
