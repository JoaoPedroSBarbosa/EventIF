# ADR-008 — Docker e Docker Compose

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
RT05 exige que qualquer pessoa suba o projeto seguindo apenas o README, com Docker como forma preferencial (`Dockerfile` + `docker-compose.yml` subindo com `docker compose up`). Era preciso decidir:
- imagens base para build e runtime;
- versão do MySQL;
- estratégia de espera entre app e banco;
- gestão de variáveis sensíveis.

## Decisão

### Imagens base
- **Build:** `maven:3.9-eclipse-temurin-21-alpine` — inclui Maven + JDK 21.
- **Runtime:** `eclipse-temurin:21-jre-alpine` — apenas JRE 21, imagem enxuta (~200 MB final).
- Multi-stage build com extração de layered JAR (`spring-boot-loader`, `dependencies`, `snapshot-dependencies`, `application`).
- Execução como usuário não-root (`app`).

### Banco
- **MySQL 8.4 (LTS)** no serviço `mysql`.
- Volume persistente `mysql-data`.
- Healthcheck com `mysqladmin ping`.
- App aguarda `depends_on: mysql: condition: service_healthy` — evita condição de corrida na subida.

### Variáveis de ambiente
- `.env.example` versionado com todos os valores padrão de desenvolvimento.
- `.env` **não** versionado (no `.gitignore`).
- Variáveis obrigatórias (`ADMIN_PASSWORD`, `DEMO_USERS_PASSWORD`) usam sintaxe `${VAR:?msg}` no compose, falhando com mensagem clara se não definidas.
- `SPRING_DATASOURCE_URL` aponta para `mysql:3306` (nome do serviço), não `localhost`.

### Portas no host
- `APP_PORT=8080` (default)
- `MYSQL_PORT=3307` (default — evita conflito com MySQL local na 3306)

## Alternativas consideradas
- **`eclipse-temurin:21-jdk-alpine` no builder:** descartada — não inclui Maven, exigiria instalação manual.
- **`openjdk:21-jre-slim`:** descartada — imagem maior, projeto do OpenJDK descontinuado.
- **`amazoncorretto:21-alpine`:** descartada — sem vantagem prática sobre Temurin.
- **MySQL 8.0:** descartada — 8.4 é a LTS atual.
- **PostgreSQL:** descartado por ADR-002.
- **Aguardar MySQL via `sleep`:** descartado — frágil e não determinístico. Healthcheck é o padrão.

## Consequências positivas
- `docker compose up` funciona do zero com `.env` copiado.
- Imagem final ~200 MB.
- Cache de camadas eficiente (layered JAR).
- Falha cedo com mensagem clara se variáveis obrigatórias faltarem.
- Hardening básico (usuário não-root).

## Consequências negativas
- Primeira build leva ~2–3 min (download de imagens e dependências Maven).
- `.env` precisa ser preenchido com duas senhas — não sobe sem isso.
- Docker Desktop + WSL2 exigidos no Windows.

## Observações
- `application-dev.properties` continua com `spring.jpa.hibernate.ddl-auto=update`. Estratégia de migração definitiva (Flyway/Liquibase) permanece **PENDENTE** em ADR-002.
- Testcontainers para testes de integração com MySQL real permanece **PENDENTE**.
- Playwright/E2E **não** está no compose; permanece decisão futura.