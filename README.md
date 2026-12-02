# eventIF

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
- RF01, RF02, RF04 — em implementação (Fase 1).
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