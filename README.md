# eventIF

Sistema web para divulgação e gerenciamento de eventos acadêmicos, como semanas de curso, congressos e jornadas.

A plataforma tem como objetivo permitir a divulgação de eventos, inscrição em atividades, controle de presença e emissão de certificados.

## Públicos
- **Participantes:** alunos, servidores e comunidade externa.
- **Organizadores:** responsáveis pela gestão de eventos e atividades.
- **Administradores:** responsáveis pela administração da plataforma.

## Tecnologias obrigatórias
- Java 21
- Spring Boot 3.x
- Spring MVC + Thymeleaf (renderização no servidor; sem SPA/React)
- Spring Data JPA + Hibernate
- Spring Security 6 (autenticação por formulário e autorização por perfil)
- MySQL
- H2 exclusivamente para testes
- Maven
- Git

## Estrutura atual
Esqueleto com Spring Boot 3.x, MVC + Thymeleaf, Spring Data JPA, Spring Security 6, MySQL e H2 exclusivamente em testes. Pacote-base: `br.edu.eventif` (ADR-003). A organização interna dos pacotes permanece PENDENTE. Nenhum requisito funcional RF01–RF14 foi implementado ainda.

O repositório ainda não possui implementação. As funcionalidades iniciais estão registradas em `docs/requirements/functional-requirements.md`. Regras não definidas estão listadas em `docs/requirements/open-questions.md`.

## Documentação
- `AGENTS.md`: instruções para agentes de desenvolvimento.
- `SKILLS.md`: práticas e conhecimento recorrentes do projeto.
- `docs/requirements/`: requisitos e regras de negócio.
- `docs/architecture/decisions/`: decisões arquiteturais.
- `docs/testing/`: estratégia de testes.

## Status dos requisitos
Os requisitos funcionais RF01–RF14 foram recebidos como escopo inicial. Ainda precisam de detalhamento e critérios de aceitação antes de serem considerados especificados e aprovados para implementação.

## Desenvolvimento

### Pré-requisitos
- Java 21
- Maven
- MySQL (para o perfil `dev`)

### Banco de dados local (MySQL)
Criar o banco e o usuário usados pelo perfil `dev`:

```sql
CREATE DATABASE eventif CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'eventif'@'localhost' IDENTIFIED BY 'eventif';
GRANT ALL PRIVILEGES ON eventif.* TO 'eventif'@'localhost';
FLUSH PRIVILEGES;