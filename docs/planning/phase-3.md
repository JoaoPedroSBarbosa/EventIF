# Plano de execução — Fase 3: inscrições e presença

**Status:** implementação e validação local concluídas em 2026-12-03; `mvn -B verify` passou (106 testes) e os cinco cenários Playwright passaram no Docker, incluindo concorrência com MySQL/InnoDB. A execução do CI ainda depende do fluxo de PR. Regras confirmadas permanecem em `functional-requirements.md` e `business-rules.md`.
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

## Contratos F3-0 para implementação

As rotas abaixo mantêm a interface Thymeleaf e seguem os prefixos já usados no projeto. O e-mail recebido de `Principal.getName()` é a identidade de segurança; IDs da URL identificam recursos, nunca o participante.

| Requisito | Método e rota | Responsável | Resultado |
|---|---|---|---|
| RF11 | `POST /participante/eventos/{eventoId}/atividades/{atividadeId}/inscricao` | A | Inscreve ou reativa a inscrição do participante autenticado; flash e redirect para o evento. |
| RF12 | `POST /participante/atividades/{atividadeId}/inscricao/cancelar` | A | Cancela somente a inscrição do participante autenticado; flash e redirect para `/participante/minhas-inscricoes`. |
| RF13 | `GET /participante/minhas-inscricoes` | B | Lista somente as inscrições do principal autenticado, ativas e canceladas. |
| RF08 | `GET /organizador/eventos/{eventoId}/atividades/{atividadeId}/inscritos` | B | Exibe inscrições ativas da atividade como lista de presença. |
| RF08 | `POST /organizador/eventos/{eventoId}/atividades/{atividadeId}/presencas` | B | Salva o conjunto de IDs de inscrição marcados; IDs não marcados das inscrições ativas da atividade ficam com `presente=false`. |
| RF10 | `GET /eventos/{id}` | B | `AtividadePublica` passa a incluir `vagasRestantes`, calculadas como `vagas - totalAtivas`. |

### Contratos de serviço e view

- **A — escrita:** `InscricaoService.inscrever(Long atividadeId, String emailParticipante)` e `cancelar(Long atividadeId, String emailParticipante)`. Ambos são transacionais; a reserva/reinscrição obtém o lock da atividade antes de contar vagas. O usuário é resolvido pelo serviço a partir do e-mail normalizado.
- **A — suporte a RF05/RF07:** atualizações em `EventoOrganizadorService` ficam sob responsabilidade de A durante a Fase 3 para apagar inscrições ao excluir atividade/evento e validar redução de vagas. Não editar esses métodos em paralelo.
- **B — leitura do participante:** `ParticipanteInscricaoService.listarInscricoes(String emailParticipante)` retorna `List<MinhaInscricaoView>`, com `eventoTitulo`, `atividadeId`, `atividadeTitulo`, início/fim formatados, estado (`ATIVA`/`CANCELADA`) e presença. A view não recebe `Usuario` ou `Inscricao` JPA.
- **B — presença:** `PresencaOrganizadorService.listarInscritos(Long eventoId, Long atividadeId, String emailOrganizador)` retorna views com ID da inscrição, nome do participante e presença; `salvarPresencas(Long eventoId, Long atividadeId, String emailOrganizador, Set<Long> inscricoesPresentes)` valida propriedade, evento iniciado e se cada ID pertence à atividade e está ativo.
- **B — vagas públicas:** acrescentar `int vagasRestantes` à view `AtividadePublica`; consulta/contagem considera apenas inscrições `ATIVA` e não deve fazer uma consulta por atividade se puder usar contagem agrupada.
- IDs e nomes acima definem a fronteira de integração, não obrigam esses nomes de classe/método se uma necessidade concreta surgir; mudanças devem ser coordenadas antes de alterar a fronteira.

### Feedback e autorização

- Toda mutação é `POST` com CSRF e usa flash attributes para sucesso/erro; após sucesso, redireciona para a página de origem apropriada.
- Participante não envia ID de usuário. Cancelar por `atividadeId` é validado no serviço pelo participante autenticado.
- As rotas `/participante/**` exigem `ROLE_PARTICIPANTE` no servidor; a navegação para “Minhas inscrições” aponta para `/participante/minhas-inscricoes`.
- Os serviços de organizador conferem que o evento pertence ao principal autenticado, que a atividade pertence ao evento e que o evento está `EVENTO_INICIADO` antes de carregar/salvar chamada.
- Identificadores fora do escopo do organizador retornam 404 conforme o padrão existente de RF05/RF07; usuário sem perfil recebe 403 pelas regras de segurança do servidor.
- Na exclusão, a interface informa que as inscrições associadas serão apagadas (RN18).

## Entregas e dependências

| Entrega | Escopo | Responsável | Dependência |
|---|---|---|---|
| **F3-0 — Contratos** | Registrar critérios de aceitação e contratos serviço/DTO entre inscrição, presença, consulta pública e views. Decisões de produto e arquitetura desta fase foram confirmadas em 2026-12-03. | A + B | Nenhuma; precede implementação dependente |
| **F3-1 — Modelo e serviço de inscrição** | Entidade/repositório `Inscricao`, unicidade, estratégia concorrente de vagas, inscrição/reinscrição/cancelamento e testes de regra/persistência; também complementos RN18/RN19 em RF05/RF07. | A | Contratos F3-0 |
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
