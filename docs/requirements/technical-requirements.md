# Requisitos técnicos — eventIF

**Status:** especificação recebida do responsável pelo produto em 2026-12-02.  
**Fonte:** seção “Requisitos técnicos” + “Seção 10” do documento de especificação.  
**Relação com outros documentos:** RTxx são requisitos *técnicos*, distintos de RFxx (funcionais), RNF (não funcionais), RNxx (regras de negócio) e RSxx (segurança). Têm este documento próprio.

## Requisitos técnicos

| ID | Requisito | Cobertura no projeto |
|---|---|---|
| **RT01** | Camadas separadas: controller → service → repository, sem regra de negócio no controller. | Aplicado em todo PR. Reforçado por `SKILLS.md §3`. |
| **RT02** | Spring Data JPA com **pelo menos uma consulta derivada** (ex.: `findByStatus`) e **uma consulta paginada**. | Satisfeito por RF09 (home pública paginada + `findByStatus`) na Fase 2. Sem implementação artificial antes. |
| **RT03** | Validação com Bean Validation (`@NotBlank`, `@Email`, `@Positive`). | `@NotBlank` e `@Email` no cadastro (PR5, Fase 1). `@Positive` em `Atividade.vagas` (Fase 2). |
| **RT04** | Dados de exemplo carregados na subida: **2 categorias**, **2 eventos com atividades**, **um usuário de cada perfil**. | **Parcial na Fase 1** (3 usuários: participante, organizador, admin). **Completo na Fase 2** (categorias, eventos e atividades). |
| **RT05** | `README.md` na raiz com todas as instruções para subir o projeto (ver “Seção 10” — conteúdo abaixo). | Elaborado progressivamente em cada PR. Polimento final em PR9 (Fase 1). |

## RT04 — detalhamento do seed

**Usuários (Fase 1 — PR2):**
- Três perfis idempotentes: `ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR` e `ROLE_ADMIN`.
- Administrador inicial obrigatório com `ADMIN_EMAIL`, `ADMIN_NAME` e `ADMIN_PASSWORD` externos. É a mesma conta inicial prevista em RS07.
- Contas de demonstração em `dev`: `participante@eventif.local` e `organizador@eventif.local`. Os e-mails podem ser sobrescritos com `DEMO_PARTICIPANTE_EMAIL` e `DEMO_ORGANIZADOR_EMAIL`. A senha é fornecida por `DEMO_USERS_PASSWORD`.
- E-mails distintos após a normalização, senhas armazenadas com BCrypt e registros existentes preservados nas próximas subidas.
- RT04 permanece parcialmente atendido até a integração das duas categorias e dos dois eventos com atividades.

**Categorias, eventos e atividades (Fase 2 — junto com RF05/RF07):**
- 2 categorias: ex. `Tecnologia`, `Educação`.
- 2 eventos, ambos `PUBLICADO`, cada um com no mínimo 1 atividade; seed proposto com **2 atividades por evento** para exercitar filtragem/listagem.
- Organizador dos 2 eventos: `organizador@eventif.local`.
- Idempotente: verifica existência antes de criar.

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

## Docker — planejamento

- **`Dockerfile`** multi-stage: build com Maven + JDK 21, runtime com JRE 21 enxuto. Imagem base sugerida: `eclipse-temurin:21-jre-alpine` (a confirmar — ver `open-questions.md`).
- **`docker-compose.yml`** com dois serviços: `app` e `mysql`. Volume persistente para o MySQL. `healthcheck` no MySQL para evitar corrida no `depends_on`. `app` aguarda `mysql` saudável antes de subir.
- **`.env.example`** na raiz com `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME`, `MYSQL_ROOT_PASSWORD`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`. Usuário copia para `.env` e ajusta.
- **URL de acesso:** `http://localhost:8080`.
- **Modo manual (sem Docker):** MySQL 8.x local + `mvn spring-boot:run`.

## Notas de compatibilidade com documentos existentes

- RT01 já era diretriz em `SKILLS.md §3`; agora é requisito formal.
- RT02 e RT04 têm partes que só podem ser cumpridas depois que as entidades de evento existirem (Fase 2). Não serão satisfeitos artificialmente na Fase 1.
- RT03 já é coberto naturalmente pelos PRs de cadastro (Fase 1) e atividade (Fase 2).
- RT05 motivou a inclusão de Docker na Fase 1 (bloco B8 e PR8) e a estrutura completa do `README.md`.