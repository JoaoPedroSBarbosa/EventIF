# Divisão de trabalho — Fase 3

**Status:** proposta para divisão entre duas pessoas, registrada em 2026-12-03; confirmar a alocação ao iniciar cada entrega.
**Plano irmão:** `phase-3.md`.
**Princípio:** evitar que A e B editem os mesmos arquivos simultaneamente. Contratos compartilhados são combinados em F3-0 antes de abrir PRs paralelas.

## Responsabilidades

### Pessoa A — modelo e ciclo de inscrição

- Entidade `Inscricao`, enum de estado, relacionamentos, índice/constraint única e repositório.
- Serviço de inscrição, reinscrição e cancelamento; validação de evento/atividade, período, estado, vagas, usuário da sessão e regras aprovadas.
- Endpoints e formulários de participante para inscrição/cancelamento, mensagens de sucesso/erro e proteção CSRF.
- Estratégia de concorrência para a última vaga, testes sob concorrência e validação de integração com MySQL.
- Testes unitários, de integração, MVC e segurança dos fluxos de RF11/RF12.

### Pessoa B — presença, consulta do participante e vagas

- Consultas/DTOs e tela “Minhas inscrições” (RF13), sem permitir consultar outra conta.
- Lista de presença de atividades (RF08), checkboxes de marcar/corrigir e validação da janela de estado `PUBLICADO`.
- Consulta de inscrições ativas e cálculo de vagas restantes no serviço público de evento (RF10), sem expor entidades JPA às views.
- Templates Thymeleaf, feedback visual, testes MVC/segurança e E2E de RF08/RF13/RF10.
- Manter a propriedade de `EventoPublicoService`, DTOs públicos e templates públicos da Fase 2; alterações no serviço de inscrição de A são solicitadas pelo contrato, não feitas em paralelo.

### Compartilhado

- F3-0: decisões, requisitos, regras, arquitetura, DTOs/assinaturas de integração e critérios de aceitação.
- E2E integrado, regressão, documentação da fase, revisão cruzada e CI (F3-5).
- Alterações em entidades/repositórios/serviços compartilhados, migrations ou `pom.xml` têm um único responsável por PR e aviso prévio.

## Ordem sugerida

| Ordem | Entrega | Responsável | Pode paralelizar? |
|---|---|---|---|
| 1 | F3-0 — fechar contratos DTO/serviço e critérios de aceitação | A + B | Não; precede trabalho paralelo |
| 2 | F3-1 — modelo e serviço de inscrição | A | Base para presença, minhas inscrições e vagas reais |
| 3 | F3-2 — interface de inscrição/cancelamento | A | Após F3-1 |
| 4a | F3-3 — Minhas inscrições e vagas restantes | B | Pode avançar após F3-1 e contrato de consulta |
| 4b | F3-4 — chamada e marcação de presença | B | Pode avançar após F3-1 |
| 5 | F3-5 — integração, E2E, revisão e fechamento | A + B | Após F3-2, F3-3 e F3-4 |

## Fronteiras de integração propostas

- A expõe operações de serviço que não recebem identidade do participante por parâmetro manipulável: a camada web fornece o principal autenticado; regras e vínculos são conferidos no serviço.
- B consome consultas/read models de inscrições ativas, inscrições do participante e vagas restantes definidos em F3-0; B não cria queries ad hoc nos controllers nem expõe `Inscricao` diretamente aos templates.
- A define o modelo persistido e as operações de escrita. B não altera `Inscricao`, seus repositórios ou o serviço de escrita para viabilizar telas.
- As operações de presença recebem apenas os IDs necessários e o valor booleano, conferindo no serviço que a atividade pertence ao organizador autenticado, que a inscrição está ativa e sem regra temporal por estado do evento.
- Cada entrega informa RF/CA cobertos, arquivos tocados, testes executados, decisão/documento atualizado e limitações.

## Coordenação

1. Registrar e revisar os contratos F3-0 antes de separar branches de A e B. As decisões de produto para concorrência, exclusão, inscrições canceladas e redução de vagas já foram aprovadas em 2026-12-03.
2. Cada pessoa mantém uma entrega/PR de cada vez; não editar o mesmo arquivo em branches paralelas.
3. PRs de A e B com dependência aguardam o merge da entrega anterior ou combinam explicitamente o contrato estável.
4. Revisão cruzada obrigatória; CI verde antes do merge.
5. Decisões não aprovadas permanecem marcadas **PENDENTE** em `docs/requirements/open-questions.md`.
6. Fase 3 não inclui RF14 nem encerra o PR9, que continua reservado para o fechamento final.
