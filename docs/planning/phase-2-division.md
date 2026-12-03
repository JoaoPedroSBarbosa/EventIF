# Divisão de trabalho — Fase 2

**Status:** proposta registrada em 2026-12-03; válida para a Fase 2 após aprovação dos critérios de aceitação de cada requisito.
**Papéis mantidos:** Pessoa A — domínio e casos de uso de Evento/Atividade; Pessoa B — Categoria, páginas públicas e E2E.
**Plano irmão:** `phase-2.md`.

**Exceção de execução:** em 2026-12-03, o responsável autorizou Pessoa B a assumir temporariamente a entrega F2-1 enquanto Pessoa A está indisponível. A divisão restante permanece como nesta proposta.

**Alocação operacional atualizada:** em 2026-12-03, o responsável informou que conduzirá todas as entregas no momento e avisará se a divisão mudar. Para o trabalho atual, Pessoa B assume F2-2, F2-3 e F2-5 além das entregas B já iniciadas; esta alocação operacional substitui o paralelismo A/B enquanto vigorar.

## 1. Propriedade por área

As áreas abaixo evitam que duas pessoas editem os mesmos arquivos em paralelo. Arquivos compartilhados de documentação e configuração exigem aviso prévio e uma única PR por vez.

### Pessoa A — domínio e gerenciamento de eventos/atividades

- Entidades JPA `Categoria`, `Evento` e `Atividade` e respectivos repositórios. Pessoa B consome os contratos desses repositórios, sem editar esses arquivos.
- Seed de categorias, eventos e atividades para RT04, preservando a propriedade do seed Java já existente.
- Services de Evento/Atividade, validação de negócio, transições de estado e autorização de propriedade do evento.
- Controllers e DTOs/formulários de gerenciamento de eventos e atividades pelo organizador.
- Testes unitários, de integração e MVC/segurança correspondentes às áreas acima.

### Pessoa B — categorias e experiência pública

- Casos de uso de administração de categorias, controllers, DTOs/formulários e templates de categoria.
- Serviço de consulta pública, controller da home e de detalhes e templates correspondentes, consumindo os métodos de repositório definidos em F2-1.
- CSS e ajustes responsivos das telas desta fase.
- Testes MVC/segurança e E2E dos fluxos públicos e da administração de categorias, conforme atores/permissões dos requisitos aprovados.
- README e documentação de execução dos fluxos, coordenando qualquer alteração compartilhada.

### Compartilhado

- `docs/requirements/*`, `docs/architecture/*`, `docs/testing/*`, `docs/planning/*`, `pom.xml`, configurações de aplicação e workflow CI.
- Antes de alterar arquivo compartilhado, combinar dono da alteração e avisar a outra pessoa. Nunca manter PRs paralelas editando o mesmo arquivo.

## 2. Ordem e paralelismo

| Ordem | Entrega | Responsável | Dependência |
|---|---|---|---|
| 1 | **F2-0 — Requisitos e contratos**, incluindo critérios de aceitação e fronteiras de integração | A + B | — |
| 2 | **F2-1 — Modelo, repositórios e seed** de Categoria/Evento/Atividade | A | F2-0 |
| 3a | **F2-2 — Administração de categorias** | B | F2-1 |
| 3b | **F2-3 — Gerenciamento de eventos e atividades** | A | F2-1 |
| 4 | **F2-4 — Home e detalhes públicos** | B | F2-1 |
| 5 | **F2-5 — Integração, regressão e fechamento** | A + B | F2-2, F2-3 e F2-4 |

F2-2, F2-3 e F2-4 podem avançar depois de F2-1 conforme suas dependências. F2-4 consome as consultas paginadas já disponíveis no repositório e mantém a conversão para DTOs no serviço de leitura pública.

## 3. Fronteiras de integração

- A define as operações de persistência de Evento/Atividade; o serviço de leitura pública de B consome as consultas de repositório definidas em F2-1 e transforma resultados em DTOs de view.
- B não altera entidades/repositórios de A para acomodar a interface; solicita mudança de contrato por coordenação.
- Exclusão de categoria precisa obedecer D8/RN08: eventos relacionados permanecem e ficam sem categoria. A disponibiliza a operação de persistência necessária na fronteira definida em F2-0; B implementa o caso de uso e sua autorização.
- As telas de gerenciamento usam `ROLE_ADMIN` para categorias e `ROLE_ORGANIZADOR` com verificação do dono para eventos, conforme matriz de acesso e RS05.
- A home lista apenas eventos `PUBLICADO`; detalhes não devem revelar eventos não publicados sem requisito que autorize isso. Critérios completos devem ser formalizados em F2-0.

## 4. Regras de coordenação

1. Um PR por pessoa de cada vez e revisão cruzada obrigatória.
2. PRs de código devem indicar RFs/CA cobertos, arquivos tocados, testes executados e decisões/documentos atualizados.
3. Não iniciar implementação de requisito cujo texto/critério de aceitação ainda esteja incompleto ou que dependa de decisão marcada **PENDENTE**.
4. Não implementar inscrições, presença ou certificados nesta fase.
5. Seguir o DoD do `AGENTS.md` e do `phase-2.md`; não declarar testes aprovados sem execução.

## 5. Situação inicial

- Decisões de produto da Fase 2 listadas em `phase-1-division.md` foram resolvidas, incluindo Q16 (limites inclusivos).
- Os 14 RFs e seus quatro grupos foram confirmados em 2026-12-03 e registrados em `functional-requirements.md`. RF08 pertence a Eventos e atividades (Organizador); RF09 e RF10 pertencem a Inscrições (Participante), conforme a divisão fornecida.
- Estratégia de evolução de esquema está aberta em `open-questions.md`.
- A Fase 1 está integrada conforme registro de status, mas PR9/README final continua reservado para o fim do projeto, conforme decisão do responsável.
