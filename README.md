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
- PostgreSQL ou MySQL
- H2 exclusivamente para testes
- Maven ou Gradle (a definir)
- Git

## Estado atual
**Fase:** levantamento e especificação de requisitos.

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
As instruções de instalação, execução e testes serão adicionadas quando a estrutura Spring Boot for criada.
