# eventIF

![CI](https://github.com/JoaoPedroSBarbosa/EventIF/actions/workflows/ci.yml/badge.svg)

Sistema web para divulgação e gerenciamento de eventos acadêmicos — semanas de curso, congressos e jornadas — com inscrição em atividades, controle de presença e emissão de certificados.

## Integrantes

> **Pendente:** preencher nomes completos e matrícula/instituição dos integrantes antes de concluir o PR9.

- [PREENCHER] — nome completo, matrícula/instituição
- [PREENCHER] — nome completo, matrícula/instituição

## Vídeo de apresentação

> **Pendente:** adicionar o link do vídeo antes de concluir o PR9.

[PREENCHER — link do vídeo]

## Públicos

- **Participantes:** alunos, servidores e comunidade externa.
- **Organizadores:** responsáveis pela gestão de eventos e atividades.
- **Administradores:** responsáveis pela administração da plataforma.

## Tecnologias

- Java 21
- Spring Boot 3.4.x
- Spring MVC + Thymeleaf (renderização no servidor; sem SPA/React)
- Spring Data JPA + Hibernate
- Spring Security 6 (autenticação por formulário e autorização por perfil)
- MySQL 8.4 (aplicação) + H2 (somente testes Maven)
- Maven
- Docker / Docker Compose
- Playwright Test, Node.js 20+ e npm (somente para E2E)

## Estado atual

**Fases 1–3 implementadas e validadas localmente.** Na Fase 3, `mvn -B verify` aprovou 106 testes e os cinco cenários Playwright passaram no Docker, incluindo concorrência pela última vaga no MySQL. A implementação do RF14 e os testes da Fase 4 já estão no `main`; sua validação final e o CI ainda precisam ser confirmados. O PR9 final continua pendente: faltam os dados dos integrantes, o link do vídeo e a revisão final.

Requisitos funcionais:

- **RF01** — cadastro público de participante implementado.
- **RF02** — autenticação por formulário e logout implementados.
- **RF04** — administração do perfil de organizador implementada.
- **RF03** — CRUD administrativo de categorias implementado na Fase 2.
- **RF05–RF07** — CRUD de eventos próprios e atividades, com ciclo de estados, implementado na Fase 2.
- **RF09–RF10** — página pública paginada/filtrada e detalhes implementados; vagas restantes agora consideram inscrições ativas.
- **RF08 e RF11–RF13** — implementados na Fase 3 e cobertos por testes Maven e Playwright.
- **RF14** — certificado imprimível implementado; validação final Maven/E2E/CI pendente.

Os planos e divisões das Fases 3 e 4 estão em [`docs/planning/`](docs/planning/). A implementação F4-1/F4-2 está no `main`; F4-3 (regressão, revisão e CI) continua pendente. A política de reimpressão está **PENDENTE** para confirmação do responsável pelo produto.

Os requisitos técnicos RT01–RT05 têm cobertura parcial ou faseada; consulte [`docs/requirements/technical-requirements.md`](docs/requirements/technical-requirements.md). RT02 está integrado às consultas da home e RT04 foi confirmado no MySQL do Docker.

## Contas de demonstração

No perfil `dev`, as contas abaixo são criadas quando ausentes. As senhas vêm das variáveis `ADMIN_PASSWORD` e `DEMO_USERS_PASSWORD` configuradas no `.env`; use somente valores locais de desenvolvimento.

| Perfil | E-mail padrão | Variável de senha |
|---|---|---|
| Administrador | `admin@eventif.local` | `ADMIN_PASSWORD` |
| Organizador | `organizador@eventif.local` | `DEMO_USERS_PASSWORD` |
| Participante | `participante@eventif.local` | `DEMO_USERS_PASSWORD` |

A aplicação também converte automaticamente os status e tipos de atividade persistidos por versões anteriores para os enums exigidos, preservando os registros.

## Pré-requisitos

**Para subir a aplicação com Docker (recomendado):**

- Docker Engine 24+ e Docker Compose v2.
- Não é necessário instalar Java, Maven ou MySQL no host.

**Para executar manualmente, sem Docker:**

- Java 21 (JDK).
- Maven 3.9+.
- MySQL 8.x local, acessível em `localhost:3306`.

**Para executar os testes E2E localmente:**

- Node.js 20+ e npm.
- A aplicação e o MySQL em execução, por Docker Compose ou instalação local.
- É possível usar Chrome ou Edge já instalados; instruções abaixo.

## Como subir o projeto

### Modo A — Docker (recomendado)

1. Clone o repositório:

   ```bash
   git clone <URL-do-repositório>
   cd eventIF
   ```

2. Copie `.env.example` para `.env` e preencha `ADMIN_PASSWORD` e `DEMO_USERS_PASSWORD` com valores locais de pelo menos oito caracteres, conforme RN-L07. O Compose falha com uma mensagem clara quando essas variáveis estão vazias ou ausentes. Ajuste `MYSQL_*`, `APP_PORT` e `MYSQL_PORT` se necessário.
3. Suba os serviços:

   ```bash
   docker compose up --build
   ```

4. Acesse `http://localhost:8080`.

Para executar em segundo plano, use `docker compose up --build -d`. Encerre com `docker compose down`. O volume persistente do MySQL é removido somente com `docker compose down -v`.

### Modo B — MySQL local

Crie o banco `eventif` e conceda ao usuário do aplicativo acesso ao esquema. Configure `ADMIN_EMAIL`, `ADMIN_NAME`, `ADMIN_PASSWORD` e `DEMO_USERS_PASSWORD` no ambiente do processo. Use `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` para configurar a conexão local.

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Funcionalidades disponíveis

### Autenticação e cadastro

Acesse `/cadastro` para criar uma conta de participante com nome, e-mail e senha de no mínimo oito caracteres. O cadastro valida o e-mail no servidor, armazena senha com BCrypt e, se aceito, redireciona para `/login`. E-mail duplicado e entradas inválidas exibem mensagens no formulário.

Em `/login`, entre com o e-mail e a senha de uma conta criada na inicialização ou pelo cadastro. O login usa sessão e redireciona para `/`. E-mail desconhecido, senha incorreta e conta inativa recebem a mesma mensagem genérica. Usuários autenticados encerram a sessão pelo botão **Sair**, que envia `POST /logout` com CSRF.

### Administração de usuários

Administradores autenticados podem abrir `/admin/usuarios` para listar usuários com paginação e conceder ou retirar o perfil de organizador. A rota `/admin/**` exige `ROLE_ADMIN`; `/organizador/**` exige `ROLE_ORGANIZADOR`.

### Administração de categorias

Administradores podem abrir `/admin/categorias` para listar, cadastrar, editar e excluir categorias. Ao excluir uma categoria, os eventos associados são preservados e ficam sem categoria (RN08). As regras de validação do nome continuam **PENDENTES**, conforme `docs/requirements/open-questions.md`.

### Eventos e atividades do organizador

Organizadores podem abrir `/organizador/eventos` para criar, listar, editar e excluir seus próprios eventos. Eventos novos começam como rascunhos; o organizador pode publicar, iniciar, encerrar, despublicar ou reabrir conforme o estado atual (D10). Excluir um evento exclui suas atividades (RN18). Pela tela **Atividades**, o organizador administra as atividades e define datas, período de inscrição, carga horária e vagas. O acesso a cada evento é restrito ao seu organizador.

### Dados iniciais

O administrador inicial é criado durante a subida da aplicação. `ADMIN_EMAIL` identifica a conta; `ADMIN_NAME` e `ADMIN_PASSWORD` são necessários para criá-la. Se o e-mail já pertence a uma conta com `ROLE_ADMIN`, ela é preservada; se pertence a uma conta sem esse perfil, a inicialização falha.

No perfil `dev`, o aplicativo também cria `participante@eventif.local` e `organizador@eventif.local` com a senha definida em `DEMO_USERS_PASSWORD`. Os e-mails podem ser ajustados por `DEMO_PARTICIPANTE_EMAIL` e `DEMO_ORGANIZADOR_EMAIL`. Os três e-mails devem ser distintos após normalização. O seed preserva registros existentes e armazena apenas hashes BCrypt. Use credenciais fictícias locais e mantenha `.env` fora do Git.

O Hibernate atualiza o esquema automaticamente somente no perfil `dev`. Em outros ambientes MySQL, provisione o esquema antes de iniciar a aplicação. Os testes Maven usam H2 em memória.

### Testes E2E

Os testes Playwright cobrem cadastro, login, e-mail duplicado e gerenciamento de evento/atividade pelo organizador. Primeiro suba a aplicação e o MySQL conforme o Modo A ou B; por padrão, os testes acessam `http://127.0.0.1:8080`.

No PowerShell, para usar Chrome ou Edge já instalados:

```powershell
cd tests/e2e
npm ci
$env:PLAYWRIGHT_CHANNEL = "chrome" # ou "msedge"
$env:E2E_DEMO_PASSWORD = "senha configurada em DEMO_USERS_PASSWORD no .env"
npm run test:headed
```

Para usar o Chromium gerenciado pelo Playwright, instale-o uma vez e execute a suíte:

```shell
cd tests/e2e
npm ci
npm run install:browsers
npm test
```

Para apontar os testes a outra URL, defina `E2E_BASE_URL`. O CI instala Playwright e Chromium, sobe aplicação e MySQL com Docker Compose, executa a suíte e publica os relatórios.

## Estrutura do projeto

- `src/main/java/br/edu/eventif/config` — configuração de segurança, codificação de senha e seed.
- `controller` — controllers MVC.
- `dto` — objetos de formulário e projeções.
- `entity` — entidades JPA de usuário, perfil, categoria, evento e atividade.
- `enums`, `exception`, `repository`, `security`, `service` e `util` — enumerações, exceções, acesso a dados, integração com Spring Security, regras de aplicação e utilitários.
- `src/main/resources/templates` — views Thymeleaf agrupadas por área.
- `src/test/java` — testes unitários, de integração, MVC e segurança.
- `tests/e2e` — pacote Playwright separado para testes ponta a ponta.
- `docs` — requisitos, regras, arquitetura, decisões, estratégia de testes e planejamento.

## Build e testes

Os testes do backend rodam com Maven:

```shell
mvn clean verify
```

Os E2E são executados separadamente conforme a seção anterior. O workflow do GitHub Actions executa as duas etapas em pushes para `main` e em Pull Requests.

## Entregue e planejado

Já existem autenticação e autorização por perfil, cadastro público, administração de usuários e categorias, gerenciamento de eventos/atividades, home e detalhes públicos, seed idempotente, Docker Compose, CI e cobertura E2E dos fluxos de cadastro e login.

Inscrições e controle de presença estão implementados na Fase 3. A implementação do certificado (RF14) está disponível na Fase 4, com validação final pendente. Regras de domínio ainda pendentes estão identificadas em [`docs/requirements/open-questions.md`](docs/requirements/open-questions.md).
