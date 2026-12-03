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
- [ADR-004 — Acúmulo de perfis via @ManyToMany](ADR-004-perfis-manytomany.md) — aceita.
- [ADR-005 — Modelo de domínio mínimo](ADR-005-modelo-dominio.md) — aceita.
- [ADR-006 — Hash de senhas com BCrypt](ADR-006-bcrypt.md) — aceita.
- [ADR-007 — CI com GitHub Actions](ADR-007-ci-github-actions.md) — aceita.
- [ADR-008 — Containerização com Docker](ADR-008-docker.md) — aceita.
- [ADR-009 — Eventos permanecem sem categoria após exclusão](ADR-009-eventos-sem-categoria.md) — aceita.
- [ADR-010 — Ciclo de vida do evento](ADR-010-ciclo-vida-evento.md) — aceita.
- [ADR-011 — Exclusão de evento e atividades associadas](ADR-011-exclusao-evento-atividades.md) — aceita.

## Decisões de processo registradas em outros documentos
- **Automação E2E:** Playwright Test em pacote npm isolado (`tests/e2e/`); Chromium no CI e canais Chrome/Edge opcionais localmente. Detalhes em [`docs/testing/test-strategy.md`](../../testing/test-strategy.md).

## Decisões a tomar futuramente
- Organização interna dos pacotes (por camada, por feature, por módulo etc.). O pacote-base já está decidido em ADR-003.
- Estratégia de migração de banco de dados (Flyway, Liquibase ou outra).
- Imagem base do `Dockerfile` (proposta: `eclipse-temurin:21-jre-alpine`).
- Versão do MySQL no `docker-compose.yml` (proposta: `mysql:8.4` LTS).
- Versão do Maven e uso de Maven Wrapper.
- Versão, charset/collation e timezone do MySQL.
- Uso de Testcontainers para testes de integração com MySQL real.
- Substituição da auto-configuração de segurança do Spring Boot (`InMemoryUserDetailsManager` com senha gerada) por autenticação real baseada em RS01–RS03, RS07. Prevista para a Fase 1.
- Configuração do `maven-surefire-plugin` para `-javaagent` do Mockito/byte-buddy, antes de começar a usar Mockito em testes unitários.
- Estratégia de concorrência para reserva de vagas (lock pessimista, otimista ou constraint), a ser decidida quando RN05 for implementada.
- Comportamento das transições de `Evento.status`.
- Efeito de `Usuario.ativo` na autenticação e sessões.
