# ADR-002 — Banco de dados relacional: MySQL

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
As tecnologias obrigatórias exigem banco relacional PostgreSQL ou MySQL. A escolha precisa ser registrada para orientar configuração, testes de integração e migrações.

## Decisão
Adotar **MySQL** como banco relacional do projeto. **PostgreSQL** é descartado. **H2** permanece restrito a testes.

## Alternativas consideradas
- **PostgreSQL:** descartado.
- **MySQL:** escolhido.
- **H2 como banco principal:** não permitido pela restrição tecnológica.

## Consequências positivas
- Compatibilidade com o ecossistema MySQL e ferramentas associadas.
- Uso do driver oficial e integração com Spring Data JPA.
- H2 em testes permite feedback rápido.

## Consequências negativas
- Testes de integração precisam garantir paridade com MySQL real; H2 pode apresentar diferenças de dialeto e comportamento.
- Divergências podem exigir uso de Testcontainers ou banco real em testes de integração (ainda não decidido).

## Observações pendentes
- Versão do MySQL.
- Charset/collation e timezone.
- Estratégia de migração de banco (Flyway, Liquibase ou outra).
- Uso ou não de Testcontainers para testes de integração com MySQL real.