# Registro de decisões arquiteturais

Decisões arquiteturais serão documentadas individualmente neste diretório, preferencialmente no formato ADR (Architecture Decision Record), com:
- Contexto e problema.
- Decisão tomada.
- Alternativas consideradas.
- Consequências positivas e negativas.
- Estado (proposta, aceita, substituída ou rejeitada).

## Decisões registradas
- [ADR-001 — Ferramenta de build: Maven](ADR-001-build-maven.md) — aceita.
- [ADR-002 — Banco de dados relacional: MySQL](ADR-002-database-mysql.md) — aceita.

## Decisões a tomar futuramente
- Estratégia de organização dos módulos/pacotes.
- Estratégia de migração de banco de dados.
- Ferramentas e execução de testes E2E.
- Estratégia de CI no GitHub Actions.
- Versão do Maven e uso de Maven Wrapper.
- Versão, charset/collation e timezone do MySQL.
- Uso de Testcontainers para testes de integração com MySQL real.