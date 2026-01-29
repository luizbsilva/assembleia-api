# 1. Indice

- [1. Indice](#1-indice)
- [2. Dominio e contexto](#2-dominio-e-contexto)
- [3. Glossario](#3-glossario)
- [4. Regras de negocio](#4-regras-de-negocio)
- [5. Casos de uso principais](#5-casos-de-uso-principais)
- [6. Eventos de negocio](#6-eventos-de-negocio)
- [7. Pontos assumidos e nao identificados](#7-pontos-assumidos-e-nao-identificados)

## 2. Dominio e contexto

- **Dominio**: cooperativismo e votacoes em assembleias. ⚠️ Assumido
- **Subdominio**: gestao de pautas e votacao.
- **Bounded context**: Votacao em assembleias.

## 3. Glossario

| Termo             | Definicao                                                 | Evidencia   |
| ----------------- | --------------------------------------------------------- | ----------- |
| Pauta             | Tema em votacao com titulo e descricao                    |             |
| Sessao de votacao | Janela de tempo para votacao em uma pauta                 |             |
| Voto              | Registro do voto de um associado em uma pauta             |             |
| Associado         | Pessoa habilitada a votar, identificada por `associadoId` | ⚠️ Assumido |
| CPF               | Identificador usado para validacao externa                |             |

## 4. Regras de negocio

- Cada pauta pode ter no maximo uma sessao de votacao aberta.
- Uma sessao deve ter duracao definida na abertura ou 1 minuto por padrao.
- Cada associado pode votar apenas uma vez por pauta.
- Votos aceitos apenas enquanto a sessao estiver aberta.
- CPF deve ser validado em servico externo antes do voto.
- Votos aceitos apenas para CPF com status `ABLE_TO_VOTE`.

## 5. Casos de uso principais

- Cadastrar pauta.
- Abrir sessao de votacao em pauta.
- Registrar voto de associado.
- Consultar resultado da votacao.

## 6. Eventos de negocio

- `assembleia.voto.registrado` quando um voto e persistido.
- `assembleia.sessao.encerrada` quando a sessao expira.

## 7. Pontos assumidos e nao identificados

- ⚠️ Assumido: conceito de associado e suas regras fora do escopo da API.
- ⚠️ Assumido: o app mobile interpreta o JSON padrao da API para construir telas.
- ❓ Nao identificado: politicas de quorum ou regras adicionais de aprovacao.
