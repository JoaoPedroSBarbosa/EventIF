# Plano de execução — Fase 1: Autenticação e base de segurança

**Status:** plano aprovado para execução em 2026-12-02.

## Escopo

**Funcional:** RF01 (cadastro público), RF02 (login/logout), RF04 (admin gerencia perfis).  
**Segurança:** RS01–RS07 completos.  
**Infraestrutura:** CI, Docker, testes unitários/MVC/segurança, E2E mínimo, layout Thymeleaf base, README com estrutura completa (RT05).  
**Requisitos técnicos cobertos na Fase 1:**
- RT01 — camadas (aplicado em todos os PRs).
- RT03 — `@NotBlank` e `@Email` (PR5); `@Positive` fica na Fase 2.
- RT04 — **parcial**: 3 usuários (um por perfil) no PR2; categorias/eventos/atividades na Fase 2.
- RT05 — README com a estrutura completa (Docker, usuários de teste, pacotes, extras); conteúdo de “integrantes” e “link do vídeo” a preencher pelo grupo.

**Fora de escopo:** CRUD de eventos, atividades, inscrições, certificados (Fases 2–4).

## Pré-requisitos

- Esqueleto Maven + Spring Boot 3.4.1 compilando e `mvn test` verde.
- Documentos: `domain-model.md`, `access-matrix.md`, `security-requirements.md`, `technical-requirements.md`, `business-rules.md`, `open-questions.md`, ADR-001 a ADR-006.
- Decisões: Maven, MySQL, pacote `br.edu.eventif`, BCrypt, `@ManyToMany` de perfis, senha ≥ 8 caracteres.

## Decisões resolvidas que impactam a Fase 1

| Decisão | Valor | Origem |
|---|---|---|
| Hash de senha | BCrypt (strength 10) | ADR-006 |
| Política de senha | mínimo 8 caracteres, sem complexidade | RN-L07 |
| Perfil default no cadastro | `ROLE_PARTICIPANTE` | RN-L01 |
| Acúmulo de perfis | `@ManyToMany` via entidade `Perfil` | ADR-004 |
| Primeiro admin | `ApplicationRunner` na subida (env vars com defaults de dev) | RS07 + `technical-requirements.md` |
| Rotas públicas | `/`, `/eventos/**`, `/cadastro`, `/login` | RS04 |
| Usuários seed | `participante@`/`organizador@`/`admin@eventif.local`, senha `changeme` (dev) | `technical-requirements.md` RT04 |
| Docker | `Dockerfile` + `docker-compose.yml` + `.env.example` | `technical-requirements.md` RT05 |

## Decisões pendentes que afetam a Fase 1

1. **CI com GitHub Actions.** Proposta: workflow `mvn -B verify` em push e PR. **Afeta PR1.**
2. **Imagem base do Dockerfile.** Proposta: `eclipse-temurin:21-jre-alpine`. **Afeta PR8.**
3. **Versão do MySQL no `docker-compose.yml`.** Proposta: `mysql:8.4` (LTS). **Afeta PR8.**
4. **Maven Wrapper (`mvnw`).** Afeta apenas ergonomia; não bloqueia.

## Blocos de trabalho

### Bloco B1 — Base de dados e seed parcial (dono: A)

- Entidades JPA: `Usuario`, `Perfil` (Fase 1 apenas). `Categoria`, `Evento`, `Atividade`, `Inscricao` ficam para a Fase 2.
- Repositórios: `UsuarioRepository`, `PerfilRepository`.
- `ApplicationRunner` de seed (idempotente):
  - 3 perfis (`ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR`, `ROLE_ADMIN`).
  - 3 usuários (participante, organizador, admin), todos com BCrypt e senha `changeme` em dev.
  - Admin pode ser sobrescrito por `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME` (env vars). Aviso em log se os defaults forem usados.
- Testes: unit (entidades), integration (repositórios).

### Bloco B2 — Segurança (dono: A)

- `UserDetailsService` por email (RS02).
- `BCryptPasswordEncoder` bean (RS03).
- `SecurityFilterChain` customizado (RS01) com regras RS04; CSRF habilitado.
- Testes: unit (UserDetailsService), MVC (GET/POST /login, /logout), security (rotas públicas/privadas).

### Bloco B3 — Cadastro público (dono: A)

- `@Controller` `/cadastro` (GET + POST); `CadastroService` com RN01, RN-L01, RN-L07; DTO com `@NotBlank` e `@Email` (RT03); template `cadastro.html`.
- Testes: unit (service), MVC (POST válido/inválido), integration (email duplicado).

### Bloco B4 — Admin gerencia perfis (dono: A)

- `@Controller` `/admin/usuarios` (GET listagem paginada).
- `@Controller` POST `/admin/usuarios/{id}/organizador` (conceder/retirar).
- Regra de autorização para `ROLE_ADMIN`.
- Testes: unit (service), MVC (200/403), security (self-demotion bloqueada).

### Bloco B5 — CI (dono: B)

- Workflow `.github/workflows/ci.yml` com `mvn -B verify`, conforme ADR-007.
- Upload de relatórios do Surefire como artifact.
- Badge no `README.md` (exemplo: `![CI](https://github.com/<org>/<repo>/actions/workflows/ci.yml/badge.svg)`).
- Instrução manual para ativar “Require status checks to pass before merging” em `Settings → Branches`, documentada no `README.md`.

### Bloco B6 — Layout base e navegação (dono: B)

- `templates/layout.html` (fragmentos `head`, `nav`, `footer`); `nav` com `sec:authorize`; CSS mínimo (proposta: CSS puro, sem CDN); `home.html` mínimo público.
- Testes: MVC (renderização), E2E (acesso anônimo).

### Bloco B7 — E2E mínimo (dono: B)

- Playwright configurado (proposta: `package.json` separado).
- Testes: cadastro → login → home; cadastro com email duplicado → mensagem de erro.

### Bloco B8 — Docker (dono: B)

- `Dockerfile` multi-stage (build com Maven + JDK 21; runtime com JRE 21).
- `docker-compose.yml` com `app` e `mysql`; volume persistente; `healthcheck` no MySQL; `app` aguarda `mysql` saudável.
- `.env.example` na raiz com todas as variáveis necessárias.
- **Teste:** `docker compose up` sobe app acessível em `http://localhost:8080` com 3 usuários de teste funcionando.
- Atualização do `README.md` com seção Docker.

### Bloco B9 — README completo (dono: B)

- Reforço final de `README.md` conforme RT05/Seção 10: integrantes (preencher), link do vídeo (preencher), pré-requisitos, passo a passo Docker + manual, URL, variáveis, usuários de teste, estrutura de pacotes, extras/faltando.
- Depende de PR8 (Docker) e PR5/PR6 (fluxos de auth) para descrever funcionalidades reais.

## Ordem dos Pull Requests

| PR | Escopo | Dono | Depende de |
|---|---|---|---|
| **PR1** | Workflow de CI | B | — |
| **PR2** | Entidades Usuario/Perfil + repositórios + seed (3 perfis, 3 usuários) | A | — |
| **PR3** | `UserDetailsService` + BCrypt + `SecurityFilterChain` + `login.html` | A | PR2 |
| **PR4** | Layout base + nav + `home.html` mínimo | B | PR3 |
| **PR5** | RF01 — cadastro público | A | PR3, PR4 |
| **PR6** | RF04 — admin gerencia perfis | A | PR3, PR4 |
| **PR7** | E2E mínimo (cadastro → login → home) | B | PR5, PR6 |
| **PR8** | Docker + docker-compose + `.env.example` | B | PR2 (opcional; pode começar cedo) |
| **PR9** | README completo (RT05) com integrantes, vídeo, extras | B | PR8 + todos os anteriores |

PR1, PR2 e PR8 podem rodar em paralelo desde o início. PR3 depende de PR2. PR4 depende de PR3.

## Definition of Done (por PR)

1. Compilar (`mvn clean compile`).
2. Passar todos os testes existentes (`mvn test`).
3. Adicionar/atualizar testes para o novo comportamento.
4. Atualizar documentação correspondente (`functional-requirements.md`, `business-rules.md`, ADRs, `open-questions.md`, `README.md`).
5. Respeitar RT01 (camadas) e RT03 (Bean Validation) quando aplicável.
6. Ser revisado pelo outro desenvolvedor.
7. Passar no CI (a partir do PR1).

## Riscos e mitigações

| Risco | Mitigação |
|---|---|
| Conflito em `SecurityConfig` | A é o único dono; B não altera. |
| Divergência H2 ↔ MySQL | `MODE=MySQL` no H2 + Docker-compose com MySQL real para testes manuais. |
| Senha `changeme` exposta em produção | Aviso explícito no `README.md` e no log; sobrescrita por env var; seed só em dev. |
| Dockerfile quebrado | PR8 testa `docker compose up` de ponta a ponta antes do merge. |
| Regras de negócio no controller | Review obrigatório; RT01 em DoD. |

## Comandos de verificação

```bash
mvn -v
mvn clean compile
mvn test
mvn verify
docker compose up --build