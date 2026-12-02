# Estratégia de testes — eventIF

**Status:** proposta inicial para orientar a implementação. Ferramentas e critérios serão confirmados antes da configuração do projeto.

## Objetivo
Manter um test harness contínuo para que cada evolução seja validada e não introduza regressões nos fluxos existentes.

## Camadas de teste
1. **Testes unitários:** regras e componentes isolados; utilizar mocks somente quando fizer sentido.
2. **Testes de integração:** colaboração entre serviços, repositórios, JPA e banco relacional.
3. **Testes MVC:** rotas, binding, validação, respostas e renderização esperada.
4. **Testes de segurança:** autenticação, autorização por perfil, acesso negado e isolamento dos recursos por proprietário.
5. **Testes E2E:** fluxos completos no navegador, atravessando interface, backend e banco.
6. **Regressão:** execução recorrente dos testes existentes após cada mudança relevante.

## Ferramentas candidatas
- JUnit 5 e Spring Boot Test.
- Mockito para isolamento de unidades quando apropriado.
- H2 exclusivamente para testes rápidos, conforme restrição tecnológica.
- Testcontainers pode ser avaliado para testes de integração com MySQL real.
- Playwright pode ser avaliado para automação E2E em navegador.
- Maven para build (decidido em `docs/architecture/decisions/ADR-001-build-maven.md`). GitHub Actions permanece candidata para CI; estratégia ainda pendente.

## Pipeline esperado
Em cada Pull Request:
1. Verificar formatação/qualidade estática, quando configurada.
2. Compilar.
3. Executar testes unitários.
4. Executar testes de integração.
5. Executar testes MVC e de segurança.
6. Executar E2E conforme estratégia e disponibilidade do ambiente.
7. Publicar o resultado e bloquear integração quando verificações obrigatórias falharem.

A separação entre testes rápidos e E2E pode permitir feedback rápido em cada commit e uma suíte completa em Pull Requests ou na branch principal. A política exata será definida ao configurar a CI.

## Regras para os testes
- Testes devem ser determinísticos e independentes.
- Não depender de serviços externos reais sem necessidade.
- Preparar e limpar dados de teste de forma explícita.
- Testar cenários positivos, negativos, limites e permissões.
- Para inscrições com limite de vagas, testar concorrência e garantir que a capacidade não seja excedida.
- Não considerar uma funcionalidade concluída sem testes associados aos critérios de aceitação.
- Registrar quais comandos foram executados e não declarar sucesso para testes não executados.

## Rastreabilidade
Cada requisito funcional deverá possuir critérios de aceitação e testes correspondentes. Os identificadores dos testes/casos poderão ser definidos durante o detalhamento dos requisitos.