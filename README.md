# eventIF

![CI](https://github.com/JoaoPedroSBarbosa/EventIF/actions/workflows/ci.yml/badge.svg)

Sistema web para divulgação e gerenciamento de eventos acadêmicos — semanas de curso, congressos e jornadas — com inscrição em atividades, controle de presença e emissão de certificados.

## Integrantes

- **[PREENCHER]** — nome completo, matrícula/instituição
- **[PREENCHER]** — nome completo, matrícula/instituição

## Vídeo de apresentação

**[PREENCHER — link do vídeo]**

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
- MySQL 8.4 (produção e dev) + H2 (apenas testes)
- Maven
- Docker / Docker Compose (modo preferencial)

## Estado atual

**Fase 1 em execução** — autenticação, cadastro público, administração de perfis, Docker e CI.

Status dos requisitos:
- RF02 — implementado na PR3.
- RF01 — implementado na PR5.
- RF04 — em implementação (Fase 1).
- RF03, RF05–RF14 — planejados para Fases 2–4.
- RT01–RT05 — cobertura conforme `docs/requirements/technical-requirements.md`.

## Pré-requisitos

**Modo Docker (recomendado):**
- Docker Engine 24+ e Docker Compose v2
- Nada mais precisa estar instalado na máquina

**Modo manual (sem Docker):**
- Java 21 (JDK)
- Maven 3.9+
- MySQL 8.x local, acessível em `localhost:3306`

## Como subir o projeto

### Modo A — Docker (recomendado)

1. Clone o repositório:
   ```bash
   git clone <URL-do-repositório>
   cd eventIF
   ```
2. Copie `.env.example` para `.env` e **preencha obrigatoriamente** `ADMIN_PASSWORD` e `DEMO_USERS_PASSWORD` com valores locais (mínimo 8 caracteres, RN-L07). O `docker compose` falha com mensagem clara se essas variáveis estiverem vazias ou ausentes. Ajuste `MYSQL_*`, `APP_PORT` e `MYSQL_PORT` se necessário.
3. Execute `docker compose up --build` e acesse `http://localhost:8080`.

### Modo B — MySQL local

Crie o banco `eventif` e conceda ao usuário do aplicativo acesso ao esquema. Configure `ADMIN_EMAIL`, `ADMIN_NAME`, `ADMIN_PASSWORD` e `DEMO_USERS_PASSWORD` na sessão que executará o Maven. A execução manual lê as variáveis do ambiente do processo. Use `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` para ajustar a conexão local.

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Autenticação (PR3)

Abra `http://localhost:8080/login` e entre com o e-mail e a senha de uma conta criada na inicialização. A autenticação usa sessão e redireciona para `/`. A rota inicial renderiza o template da PR4. Conta inativa, e-mail desconhecido e senha incorreta recebem a mensagem “Credenciais inválidas”.

As rotas em `/admin/**` exigem o perfil de administrador e as rotas em `/organizador/**` exigem o perfil de organizador. O logout usa um formulário `POST /logout` com token CSRF. Na PR3, esse formulário está disponível na página de acesso negado para usuários autenticados.

### Cadastro público (PR5)

Em `/cadastro`, informe nome, um e-mail válido e uma senha com pelo menos oito caracteres. O cadastro cria uma conta ativa de participante e redireciona para `/login` com uma confirmação. Em caso de erro, o formulário mantém o nome e o e-mail preenchidos.

### Usuários iniciais e testes

O administrador inicial é criado em todos os perfis. `ADMIN_EMAIL` identifica a conta e é obrigatório na inicialização. `ADMIN_NAME` e `ADMIN_PASSWORD` são necessários para criar a conta. Se o e-mail já pertence a uma conta com `ROLE_ADMIN`, a conta é preservada. Se pertence a uma conta sem esse perfil, a inicialização falha.

Em `dev`, o aplicativo também cria `participante@eventif.local` e `organizador@eventif.local` com a senha de `DEMO_USERS_PASSWORD`. Os e-mails podem ser definidos com `DEMO_PARTICIPANTE_EMAIL` e `DEMO_ORGANIZADOR_EMAIL`. Os três e-mails devem ser distintos após a normalização. O seed preserva registros existentes e armazena apenas hashes BCrypt. Use credenciais locais fictícias para demonstração e mantenha o `.env` fora do Git.

O Hibernate atualiza o esquema automaticamente somente no perfil `dev`. Em outros ambientes com MySQL, provisione o esquema antes de iniciar a aplicação. Os testes usam H2 em memória e credenciais fictícias próprias.

```shell
mvn clean compile verify
```

A PR2 cobre a inicialização dos perfis e usuários do RT04. O requisito completo depende da integração das duas categorias e dos dois eventos com atividades.