# Plano de execução — Fase 2: categorias, eventos e atividades

**Status:** atualizado em 2026-12-03 com os 14 RFs confirmados pelo responsável pelo produto.
**Dependências:** base da Fase 1 integrada; decisões de produto da Fase 2 registradas em `phase-1-division.md` e `open-questions.md`.
**Divisão de trabalho:** `phase-2-division.md`.

**Progresso em 2026-12-03:** F2-1 (modelo e seed), F2-2 (administração de categorias), F2-3 (gerenciamento de eventos e atividades) e F2-4 (home e detalhes públicos) implementados. `mvn -B verify` passou com 93 testes, e o responsável confirmou que todos os cenários E2E passaram no Docker após reconstruir o serviço `app`. RT02 e RT04 foram verificados; consultas no MySQL confirmaram 2 categorias, 2 eventos publicados com 4 atividades e usuários nos três perfis. F2-5: verificações, revisão final e documentação concluídas. RF10 exibe capacidade total; vagas restantes reais dependem das inscrições da Fase 3.

## Escopo

- **RF03, RF05–RF07 e RF09–RF10:** categorias, eventos/atividades próprios do organizador, listagem pública paginada com filtro por categoria e detalhes públicos do evento com atividades e capacidade total; vagas restantes reais dependem da Fase 3.
- Trilhas planejadas: administração de categorias; gerenciamento de eventos e atividades pelo organizador responsável; home e detalhes públicos de eventos.
- Completar RT02 por consulta derivada e listagem paginada.
- Completar RT04 com categorias, eventos e atividades de exemplo, preservando os usuários da Fase 1.
- Testes unitários, de integração, MVC/segurança e E2E para os fluxos entregues.

## Fora do escopo

- Inscrições, cancelamento/reinscrição e presença (Fase 3, RF08 e RF11–RF13).
- Certificados (Fase 4, RF14).
- Funcionalidades que não estejam entre os 14 RFs obrigatórios ou não tenham decisão aprovada.

## Contratos de integração

- `EventoPublicoService` (B) transforma entidades em DTOs para as views, sem expor entidades JPA aos templates. A home recebe uma página de eventos publicados, categorias e filtro opcional; a consulta é paginada e aceita categoria.
- A página de detalhes recebe `EventoPublico` com suas atividades ordenadas por início. IDs inexistentes e eventos não publicados retornam a página indisponível com HTTP 404. A tela apresenta vagas totais; vagas restantes reais aguardam a implementação de inscrições (Fase 3).
- A trilha de Categoria de B usa os repositórios disponibilizados por A; excluir categoria limpa a associação dos eventos sem excluí-los (RN08/ADR-009), em uma operação transacional.
- Vagas restantes = `vagas` menos inscrições ativas. A contagem real depende de RF11, implementado na Fase 3; não exibir valor fictício antes dessa integração.
- A autorização é aplicada no servidor: `ROLE_ADMIN` para categorias; `ROLE_ORGANIZADOR` e verificação de propriedade para gerenciamento de eventos; páginas públicas conforme a matriz de acesso.
- As telas de categorias usam `List<CategoriaAdminView>` no atributo `categorias` (campos `id`, `nome`), `CategoriaForm` no atributo `categoriaForm` (campo `nome`) e `Long categoriaId` na edição. Rotas propostas para o controller de B: `GET /admin/categorias`, `GET /admin/categorias/nova`, `POST /admin/categorias`, `GET /admin/categorias/{id}/editar`, `POST /admin/categorias/{id}` e `POST /admin/categorias/{id}/excluir`.

## Portões antes de implementar cada requisito

1. Os 14 RFs obrigatórios estão registrados em `functional-requirements.md` conforme a definição fornecida pelo responsável pelo produto; critérios complementares devem permanecer fiéis a essas definições e regras aprovadas.
2. Resolver regras técnicas marcadas **PENDENTE** quando bloquearem requisito. A estratégia definitiva de evolução do esquema consta como aberta em `open-questions.md`; `ddl-auto=update` segue como configuração temporária de desenvolvimento (ADR-002).

Decisões de produto já confirmadas e aplicáveis incluem: eventos podem não ter categoria (RN14); categoria excluída deixa eventos sem categoria (RN08); publicação sem atividades é permitida (RN13); ciclo e ações de estado do evento (RN15/RN16 e ADR-010); home lista apenas eventos `PUBLICADO` (RN-L03); período de inscrição da atividade tem limites inclusivos (RN09). A Fase 2 não implementa inscrições.

## Sequência proposta de entregas

| Entrega | Responsável | Resultado | Dependência |
|---|---|---|---|
| **F2-0 — Requisitos e contratos** | A + B | RFs organizados conforme a definição do responsável, critérios rastreáveis e contratos de integração entre serviços e telas; pendências técnicas registradas. | Nenhuma; bloqueia código do RF correspondente |
| **F2-1 — Modelo e persistência** | A | Entidades `Categoria`, `Evento` e `Atividade`, repositórios, associações/constraints aprovadas e seed idempotente para RT04. | F2-0 para decisões necessárias ao modelo |
| **F2-2 — Administração de categorias** | B | Casos de uso, rotas, formulários e telas para administração de categoria; exclusão deixa eventos associados sem categoria. | F2-1 |
| **F2-3 — Eventos e atividades do organizador** | A (planejado); B (execução atual) | Casos de uso, rotas e formulários de gerenciamento, validações e transições aprovadas; organizador só administra os próprios eventos. | F2-1 e critérios detalhados |
| **F2-4 — Home e detalhes públicos** | B | Templates Thymeleaf e controller de home com paginação/filtro por categoria; detalhes com atividades e capacidade total (RF09/RF10). | F2-1; contagem real de inscrições integra na Fase 3 |
| **F2-5 — Integração e encerramento** | A + B (planejado); B (execução atual) | Revisão, suíte de regressão/E2E afetada, documentação e atualização de RT02/RT04. | F2-2, F2-3 e F2-4 |

No planejamento original, F2-2 e F2-3 avançam em paralelo depois de F2-1. A alocação operacional atual é sequencial pela Pessoa B, conforme `phase-2-division.md`. F2-4 usa o serviço de consulta pública e os métodos paginados de repositório já integrados; o contrato entregue está registrado acima. Vagas restantes devem ser calculadas como capacidade menos inscrições ativas; a contagem real só se completa quando RF11 for implementado na Fase 3.

## Definition of Done da fase

- Cada RF implementado tem critérios de aceitação rastreáveis e testes correspondentes.
- Regras de negócio permanecem na camada de serviço; autorização é aplicada no servidor.
- Formulários usam Bean Validation e apresentam erros por campo quando aplicável.
- Consultas públicas atendem RT02 com paginação e consulta derivada sem duplicar a mesma exigência artificialmente.
- Seed RT04 é idempotente e não substitui dados reais existentes.
- Compilação, testes unitários, integração, MVC/segurança e E2E pertinente executados; resultados e limitações registrados.
- Documentação e CI atualizadas; revisão cruzada concluída antes do merge.

## Riscos e pendências

- Critérios complementares de validação e apresentação que não constem na descrição confirmada dos RFs permanecem **PENDENTES**; não completar lacunas por inferência.
- Estratégia de migração/evolução do esquema relacional continua em aberto.
- Períodos de inscrição estão definidos por atividade, mas não implementar fluxo de inscrição nesta fase.
- A estratégia de concorrência para última vaga foi aprovada em RN20/ADR-012; implementação e validação com MySQL pertencem à Fase 3.
