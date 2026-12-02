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
- [ADR-003 — Pacote-base da aplicação: br.edu.eventif](ADR-003-pacote-base.md) — aceita.

## Decisões a tomar futuramente
- Organização interna dos pacotes (por camada, por feature, por módulo etc.). O pacote-base já está decidido em ADR-003.
- Estratégia de migração de banco de dados.
- Ferramentas e execução de testes E2E.
- Estratégia de CI no GitHub Actions.
- Versão do Maven e uso de Maven Wrapper.
- Versão, charset/collation e timezone do MySQL.
- Uso de Testcontainers para testes de integração com MySQL real.