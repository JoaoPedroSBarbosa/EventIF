# Estratégia de testes — eventIF

**Status:** atualizada em 2026-12-03. A suíte Maven cobre testes unitários, de integração, MVC e segurança (`mvn -B verify`: 106 testes aprovados na validação da Fase 3). Playwright Test cobre cadastro/autenticação, gerenciamento de eventos e atividades, inscrição/cancelamento/reinscrição, presença e certificado imprimível. Os testes de certificado foram adicionados na Fase 4; seus resultados de execução devem ser registrados em F4-3.

## Objetivo
Manter um test harness contínuo para que cada evolução seja validada e não introduza regressões nos fluxos existentes.

## Camadas de teste
1. **Testes unitários:** regras e componentes isolados; utilizar mocks somente quando fizer sentido.
2. **Testes de integração:** colaboração entre serviços, repositórios, JPA e banco relacional.
3. **Testes MVC:** rotas, binding, validação, respostas e renderização esperada.
4. **Testes de segurança:** autenticação, autorização por perfil, acesso negado e isolamento dos recursos por proprietário.
5. **Testes E2E:** fluxos completos no navegador, atravessando interface, backend e banco.
6. **Regressão:** execução recorrente dos testes existentes após cada mudança relevante.

## Ferramentas
- JUnit 5 e Spring Boot Test.
- Mockito para isolamento de unidades quando apropriado.
- H2 exclusivamente para testes rápidos, conforme restrição tecnológica.
- Playwright Test para E2E, isolado em `tests/e2e/` com Node.js e npm; os cenários exercitam inscrição, cancelamento, reinscrição, presença, concorrência pela última vaga e o fluxo de certificado.
- Chromium gerenciado pelo Playwright é usado no CI. Localmente, `PLAYWRIGHT_CHANNEL=chrome` ou `PLAYWRIGHT_CHANNEL=msedge` seleciona o navegador instalado.
- Testcontainers pode ser avaliado futuramente para testes de integração com MySQL real.
- Maven para build (ADR-001) e GitHub Actions para CI (ADR-007).

## Pipeline esperado
No workflow `.github/workflows/ci.yml`, em cada Pull Request e push para `main`:
1. Executar `mvn -B verify`, que compila, testa e empacota a aplicação.
2. Instalar as dependências E2E e o Chromium do Playwright.
3. Subir aplicação e MySQL com Docker Compose usando credenciais fictícias do job.
4. Aguardar a rota de login e executar `npm test` em `tests/e2e/`.
5. Encerrar containers e volumes do job e publicar os relatórios Surefire e Playwright como artifacts.

Para execução local, siga `tests/e2e/README.md`. É possível usar Chrome/Edge instalados ou instalar o Chromium gerenciado pelo Playwright.

## Regras para os testes
- Testes devem ser determinísticos e independentes.
- Não depender de serviços externos reais sem necessidade.
- Preparar e limpar dados de teste de forma explícita.
- Testar cenários positivos, negativos, limites e permissões.
- Para inscrições com limite de vagas, testar concorrência contra MySQL/InnoDB e garantir que a capacidade não seja excedida; H2 sozinho não valida a semântica de lock usada em produção (RN20/ADR-012).
- Não considerar uma funcionalidade concluída sem testes associados aos critérios de aceitação.
- Registrar quais comandos foram executados e não declarar sucesso para testes não executados.

## Rastreabilidade
Cada requisito funcional deverá possuir critérios de aceitação e testes correspondentes. Os identificadores dos testes/casos poderão ser definidos durante o detalhamento dos requisitos.
