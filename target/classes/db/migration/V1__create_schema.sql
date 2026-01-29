-- V1__create_schema.sql
-- Objetivo: criar schema base para pautas, sessoes e votos
-- Data: 2026-01-29
-- Autor: assembleia-api

CREATE SEQUENCE SEQ_PAUTA START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_SESSAO START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_VOTO START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE pauta (
    id NUMBER(19) PRIMARY KEY,
    titulo VARCHAR2(120) NOT NULL,
    descricao VARCHAR2(400),
    criada_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE sessao_votacao (
    id NUMBER(19) PRIMARY KEY,
    pauta_id NUMBER(19) NOT NULL,
    aberta_em TIMESTAMP WITH TIME ZONE NOT NULL,
    encerra_em TIMESTAMP WITH TIME ZONE NOT NULL,
    encerrada_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_sessao_pauta FOREIGN KEY (pauta_id) REFERENCES pauta(id),
    CONSTRAINT uk_sessao_pauta UNIQUE (pauta_id)
);

CREATE TABLE voto (
    id NUMBER(19) PRIMARY KEY,
    pauta_id NUMBER(19) NOT NULL,
    associado_id VARCHAR2(60) NOT NULL,
    cpf VARCHAR2(11) NOT NULL,
    valor VARCHAR2(3) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_voto_pauta FOREIGN KEY (pauta_id) REFERENCES pauta(id),
    CONSTRAINT uk_voto_pauta_associado UNIQUE (pauta_id, associado_id)
);
