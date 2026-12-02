# ADR-007 — CI com GitHub Actions

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
O projeto precisa de integração contínua (CI) para que todo push e Pull Request seja compilado e testado automaticamente, reduzindo o risco de regressões e divergências entre máquinas de desenvolvimento. O repositório já está no GitHub.

## Decisão
Adotar **GitHub Actions** como serviço de CI, com um workflow `.github/workflows/ci.yml` que executa `mvn -B verify` em push na branch `main` e em Pull Requests que a tenham como destino.

## Alternativas consideradas
- **GitLab CI:** descartado; o repositório está no GitHub.
- **Jenkins:** descartado; exigiria infraestrutura própria e configuração adicional, sem ganho no escopo.
- **CirculeCI / Travis / outros:** descartados; integração pior com o GitHub e sem vantagem sobre Actions.
- **Não ter CI:** descartado; AGENTS.md §5 exige harness contínuo, e CI é a forma padrão de garantir isso.

## Consequências positivas
- Feedback automático em cada PR.
- Badge de status no README.
- Reduz “funciona na minha máquina” e previne merge de código quebrado.
- Custo zero no plano gratuito para o tamanho do projeto.
- Histórico de execuções por PR.

## Consequências negativas
- Requer um arquivo `.yml` versionado e ajuste de cache conforme o projeto crescer.
- Testes E2E podem exigir ajustes posteriores (ex.: instalar Playwright no runner) — não cobertos no workflow inicial.

## Observações
- O job roda em `ubuntu-latest`, com Java 21 (`temurin`) e cache Maven.
- E2E (Playwright) **não** faz parte do workflow inicial. Será avaliado no PR7.
- Proteção de branch (`Require status checks to pass before merging`) é configuração do GitHub, não versionada no repositório; passo manual documentado no README.
- Critérios de “CI verde” no DoD dos PRs passam a valer a partir do PR1.