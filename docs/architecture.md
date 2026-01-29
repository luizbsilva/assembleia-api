# 1. Indice

- [1. Indice](#1-indice)
- [2. Visao C4](#2-visao-c4)
- [3. Diagramas (C4)](#3-diagramas-c4)
- [4. Fluxos principais](#4-fluxos-principais)
- [5. Dependencias internas e externas](#5-dependencias-internas-e-externas)
- [6. Padroes arquiteturais](#6-padroes-arquiteturais)
- [7. Limitacoes e restricoes](#7-limitacoes-e-restricoes)

## 2. Visao C4

### 2.1 Contexto

O microsservico expõe uma API REST para um app mobile e integra com um servico externo de validacao de CPF, publica eventos em Kafka e persiste dados em Oracle. 

### 2.2 Container

- API REST em Spring Boot.
- Banco Oracle para persistencia.
- Kafka como broker de eventos.
- Servico externo para validacao de CPF.

## 3. Diagramas (C4)

### 3.1 C4 Nivel 1 - Contexto

```mermaid
flowchart LR
  subgraph Sistema
    API[Assembleia API]
  end
  Mobile[App Mobile] -->|REST JSON| API
  API -->|HTTP GET /users/{cpf}| CPF[Servico de Validacao CPF]
  API -->|Eventos| Kafka[(Kafka)]
  API -->|JPA| Oracle[(Oracle)]
```

### 3.2 C4 Nivel 2 - Container

```mermaid
flowchart TB
  subgraph AssembleiaAPI[Assembleia API]
    Controller[REST Controllers]
    Service[Services]
    Repository[JPA Repositories]
  end
  Mobile[App Mobile] --> Controller
  Controller --> Service
  Service --> Repository
  Service --> Kafka[(Kafka)]
  Service --> CPF[Servico de Validacao CPF]
  Repository --> Oracle[(Oracle)]
```

### 3.3 C4 Nivel 3 - Componentes

```mermaid
flowchart TB
  subgraph AssembleiaAPI[Assembleia API]
    PautaController[PautaController]
    SessaoController[SessaoController]
    VotoController[VotoController]
    PautaService[PautaService]
    SessaoService[SessaoVotacaoService]
    VotoService[VotoService]
    PautaRepo[PautaRepository]
    SessaoRepo[SessaoVotacaoRepository]
    VotoRepo[VotoRepository]
    CpfClient[CpfValidationClient]
    EventPublisher[KafkaEventPublisher]
  end
  PautaController --> PautaService
  SessaoController --> SessaoService
  VotoController --> VotoService
  PautaService --> PautaRepo
  SessaoService --> SessaoRepo
  SessaoService --> EventPublisher
  VotoService --> VotoRepo
  VotoService --> CpfClient
  VotoService --> EventPublisher
```

## 4. Fluxos principais

1. Cadastro de pauta: request -> controller -> service -> repository -> response. 
2. Abertura de sessao: request -> sessao service -> persistencia -> response.
3. Registro de voto: validacao CPF -> sessao aberta -> persistencia -> evento Kafka.
4. Encerramento automatico: job periodico fecha sessoes expiradas e publica evento. 

## 5. Dependencias internas e externas

- **Internas**: Spring Boot Web, Spring Data JPA, Spring Kafka. 
- **Externas**: Oracle, Kafka e servico de validacao de CPF. 

## 6. Padroes arquiteturais

- Camadas Controller -> Service -> Repository. 
- Publicacao de eventos de dominio via Kafka. 
- Configuracoes por propriedades e variaveis de ambiente. 
- Organizacao por DDD com pacotes `api`, `application`, `domain` e `infrastructure`. 

## 7. Limitacoes e restricoes

- Sem autenticação e autorizacao no escopo atual. 
- Dependencia de disponibilidade do servico de CPF e Kafka. 
