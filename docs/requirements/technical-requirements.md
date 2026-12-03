# Requisitos técnicos — eventIF

**Status:** especificação recebida do responsável pelo produto em 2026-12-02.  
**Fonte:** seção “Requisitos técnicos” + “Seção 10” do documento de especificação.  
**Relação com outros documentos:** RTxx são requisitos *técnicos*, distintos de RFxx (funcionais), RNF (não funcionais), RNxx (regras de negócio) e RSxx (segurança). Têm este documento próprio.

## Requisitos técnicos

| ID | Requisito | Cobertura no projeto |
|---|---|---|
| **RT01** | Camadas separadas: controller → service → repository, sem regra de negócio no controller. | Aplicado em todo PR. Reforçado por `SKILLS.md §3`. |
| **RT02** | Spring Data JPA com **pelo menos uma consulta derivada** (ex.: `findByStatus`) e **uma consulta paginada**. | Métodos derivados e paginados de `EventoRepository` integrados à home; cobertura de integração/MVC aprovada em H2 por `mvn -B verify` em 2026-12-03. |
| **RT03** | Validação com Bean Validation (`@NotBlank`, `@Email`, `@Positive`). | `@NotBlank` e `@Email` no cadastro (Fase 1). `@NotBlank`/`@NotNull` em evento e `@NotNull`, `@Positive` e `@Digits` em campos de atividade implementados na F2-3. |
| **RT04** | Dados de exemplo carregados na subida: **2 categorias**, **2 eventos com atividades**, **um usuário de cada perfil**. | **Verificado em 2026-12-03 no MySQL do Docker:** 2 categorias, 2 eventos publicados com 4 atividades e ao menos 1 usuário em cada perfil (`ROLE_ADMIN`: 1; `ROLE_ORGANIZADOR`: 1; `ROLE_PARTICIPANTE`: 7). |
| **RT05** | `README.md` na raiz com todas as instruções para subir o projeto (ver “Seção 10” — conteúdo abaixo). | Elaborado progressivamente em cada PR. Polimento final em PR9 (Fase 1). |

## RT04 — detalhamento do seed

**Usuários (Fase 1 — PR2):**
- Três perfis idempotentes: `ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR` e `ROLE_ADMIN`.
- Administrador inicial obrigatório com `ADMIN_EMAIL`, `ADMIN_NAME` e `ADMIN_PASSWORD` externos. É a mesma conta inicial prevista em RS07.
- Contas de demonstração em `dev`: `participante@eventif.local` e `organizador@eventif.local`. Os e-mails podem ser sobrescritos com `DEMO_PARTICIPANTE_EMAIL` e `DEMO_ORGANIZADOR_EMAIL`. A senha é fornecida por `DEMO_USERS_PASSWORD`.
- E-mails distintos após a normalização, senhas armazenadas com BCrypt e registros existentes preservados nas próximas subidas.
- Em 2026-12-03, consulta no MySQL do Docker confirmou ao menos uma conta de cada perfil; há sete participantes no banco devido aos cenários E2E.

**Categorias, eventos e atividades (Fase 2 — junto com RF05/RF07):**
- 2 categorias: ex. `Tecnologia`, `Educação`.
- 2 eventos, ambos `PUBLICADO`, cada um com no mínimo 1 atividade; seed proposto com **2 atividades por evento** para exercitar filtragem/listagem.
- Organizador dos 2 eventos: `organizador@eventif.local`.
- Seed de desenvolvimento implementado em `EventoSeedRunner`, idempotente por nome de categoria e título/organizador de evento. Em 2026-12-03, consultas manuais ao MySQL do Docker confirmaram 2 categorias, 2 eventos `PUBLICADO`, 4 atividades e pelo menos um usuário em cada perfil; o banco tinha 1 `ROLE_ADMIN`, 1 `ROLE_ORGANIZADOR` e 7 `ROLE_PARTICIPANTE`.

## RT05 — conteúdo mínimo do `README.md` (Seção 10)

O `README.md` deve permitir que **qualquer pessoa** suba o projeto apenas seguindo suas instruções. **Forma preferencial: Docker** (`Dockerfile` + `docker-compose.yml` com a aplicação e o banco, subindo com `docker compose up`). **Sem Docker**, as instruções manuais devem ser completas.

**Conteúdo mínimo obrigatório:**
1. Nome do projeto e dos integrantes.
2. Link do vídeo.
3. Pré-requisitos (versões de Java, Docker, banco).
4. Passo a passo para subir o projeto e a URL de acesso.
5. Variáveis de ambiente ou configurações necessárias.
6. Usuários de teste e senhas de cada perfil.
7. Visão geral da estrutura do projeto (pacotes principais).
8. Extras implementados e o que ficou faltando, se for o caso.

## Docker — implementação

- **`Dockerfile`** multi-stage: build com `maven:3.9-eclipse-temurin-21-alpine`, runtime com `eclipse-temurin:21-jre-alpine` (ADR-008).
- **`docker-compose.yml`** com dois serviços (`app`, `mysql:8.4`), volume persistente, healthcheck no MySQL e `depends_on: condition: service_healthy`.
- **`.env.example`** versionado. `.env` ignorado pelo Git.
- Variáveis obrigatórias usam `${VAR:?msg}` no compose para falhar cedo com mensagem clara.
- **URL de acesso:** `http://localhost:8080`.
- **Modo manual (sem Docker):** MySQL 8.x local + `mvn spring-boot:run -Dspring-boot.run.profiles=dev`.

## Notas de compatibilidade com documentos existentes

- RT01 já era diretriz em `SKILLS.md §3`; agora é requisito formal.
- RT02 e RT04 têm partes que só podem ser cumpridas depois que as entidades de evento existirem (Fase 2). Não serão satisfeitos artificialmente na Fase 1.
- RT03 já é coberto naturalmente pelos PRs de cadastro (Fase 1) e atividade (Fase 2).
- RT05 motivou a inclusão de Docker na Fase 1 (bloco B8 e PR8) e a estrutura completa do `README.md`.
