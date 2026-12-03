# Plano de execução — Fase 3: inscrições e presença

**Status:** planejamento atualizado em 2026-12-03 após aprovação das decisões bloqueadoras de inscrições; regras confirmadas permanecem em `functional-requirements.md` e `business-rules.md`.
**Dependências:** Fase 2 integrada; contratos de integração e decisões bloqueadoras desta fase resolvidos antes dos respectivos PRs.
**Divisão:** `phase-3-division.md`.

## Escopo

- **RF11:** inscrição em atividade por participante autenticado, com validação do evento publicado, período inclusivo, vaga disponível e unicidade por participante/atividade; reinscrição reativa a mesma linha conforme RN10.
- **RF12:** cancelamento da própria inscrição antes de `EVENTO_ENCERRADO`, conforme RN06/RN17.
- **RF08:** lista de inscrições ativas por atividade e edição de presença por checkbox, exclusivamente pelo organizador do evento e enquanto `Evento.status` for `EVENTO_INICIADO`.
- **RF13:** página “Minhas inscrições”, isolada para o participante da sessão, exibindo presença.
- **RF10 (complemento):** vagas restantes reais = capacidade da atividade menos inscrições ativas.
- Testes unitários, integração, MVC/segurança e E2E dos fluxos entregues; documentação e rastreabilidade dos RFs.

## Regras aprovadas que guiam a implementação

- `Inscricao` tem uma linha por `(usuario_id, atividade_id)`, estado `ATIVA` ou `CANCELADA`, `dataHora` e `presente` booleano.
- Inscrever exige evento `PUBLICADO`, instante dentro do período inclusivo de inscrição da atividade e vaga disponível (RN03/RN05/RN09).
- Não há inscrições duplicadas ativas; reinscrever valida novamente as regras, reutiliza a linha, atualiza `dataHora` e zera presença (RN04/RN10).
- Conflito de horário não bloqueia inscrição (RN11).
- Cancelamento é permitido antes de o evento alcançar `EVENTO_ENCERRADO`; inscrição cancelada não aparece na chamada e presença anterior não conta para certificado (RN06/RN17).
- Presença pode ser marcada ou corrigida em qualquer momento em que o evento esteja `EVENTO_INICIADO` (RN12). Só inscrições ativas são editáveis/listadas na chamada.
- Usuário participante é derivado da sessão; nunca aceitar `usuarioId` do formulário. Organizador só acessa atividades dos próprios eventos (RS05/RS06).

## Entregas e dependências

| Entrega | Escopo | Responsável | Dependência |
|---|---|---|---|
| **F3-0 — Contratos** | Registrar critérios de aceitação e contratos serviço/DTO entre inscrição, presença, consulta pública e views. Decisões de produto e arquitetura desta fase foram confirmadas em 2026-12-03. | A + B | Nenhuma; precede implementação dependente |
| **F3-1 — Modelo e serviço de inscrição** | Entidade/repositório `Inscricao`, unicidade, estratégia concorrente de vagas, inscrição/reinscrição/cancelamento e testes de regra/persistência. | A | F3-0 |
| **F3-2 — Interface de inscrição do participante** | Ações de inscrever/cancelar, mensagens flash e validação/autorização MVC; E2E correspondente. | A | F3-1 |
| **F3-3 — Minhas inscrições e vagas** | Consulta isolada do participante, presença exibida, estados ativo/cancelado e vagas restantes em detalhes públicos; testes MVC/integração. | B | Contratos F3-0 e modelo/serviço F3-1 |
| **F3-4 — Lista de presença e marcação** | Lista de inscrições ativas, checkboxes para marcar/corrigir presença, validação de estado do evento e propriedade do organizador. | B | F3-1 e contratos F3-0 |
| **F3-5 — Integração e fechamento** | Fluxos E2E ponta a ponta, regressão, revisão cruzada, rastreabilidade, documentação e confirmação no Docker/CI. | A + B | F3-2, F3-3 e F3-4 |

## Decisões aprovadas para a fase

- **Concorrência (RN20/ADR-012):** lock pessimista da atividade, contagem e gravação na mesma transação; manter constraint única por participante/atividade. A estratégia deve ser validada contra MySQL/InnoDB.
- **Exclusão (RN18/ADR-011):** excluir atividade/evento também apaga inscrições ativas e canceladas associadas; a interface deve informar essa consequência.
- **RF13:** “Minhas inscrições” mostra estados ativos e cancelados claramente; a reinscrição atualiza o mesmo registro, sem histórico de ciclos.
- **Capacidade (RN19):** não permitir reduzir vagas abaixo das inscrições ativas.

Permanecem pendentes outras questões do produto que não bloqueiam os RFs desta fase. Não introduzir regras adicionais para casos de borda por inferência; atualizar os documentos se novas decisões forem aprovadas.

## Definition of Done da fase

- Cada critério de aceitação de RF08, RF11, RF12 e RF13 possui teste correspondente; RF10 calcula vagas restantes com inscrições ativas.
- Camadas respeitam controller → service → repository; autorização e propriedade são validadas no servidor.
- Corrida pela última vaga foi reproduzida/testada com a estratégia escolhida; unicidade por participante/atividade é garantida no banco.
- Cancelamento, reinscrição, presença anterior, chamada e cálculo de vagas respeitam RN10/RN17.
- `mvn -B verify`, E2E dos fluxos afetados e CI foram executados; limitações são registradas.
- Docs, README pertinente, regras, decisões e questões em aberto estão atualizados; revisão cruzada concluída.

## Fora do escopo

- **RF14 — certificados**, planejado para a Fase 4.
- Histórico de ciclos de inscrição, pois foi explicitamente descartado em RN10.
- Notificações por e-mail ou funcionalidades sem requisito aprovado.
