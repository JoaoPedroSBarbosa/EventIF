# Modelo de domínio — eventIF

**Status:** modelo revisado em 2026-12-03 após decisões de produto D8, D10, Q16, Q18 e Q33.
**Fonte:** seção “3 Modelo de domínio” do documento de especificação, complementada por decisões D-A1/D-A2/D-A3.

## Entidades

| Entidade | Atributos mínimos | Relacionamentos |
|---|---|---|
| **Usuario** | `id`, `nome`, `email` (único), `senha` (BCrypt), `ativo` | `@ManyToMany` com `Perfil` |
| **Perfil** | `id`, `nome` (`ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR`, `ROLE_ADMIN`) | `@ManyToMany` com `Usuario` |
| **Categoria** | `id`, `nome` | `@OneToMany` com `Evento` |
| **Evento** | `id`, `titulo`, `descricao`, `local`, `dataInicio`, `dataFim`, `status` (`RASCUNHO`, `PUBLICADO`, `EVENTO_INICIADO`, `EVENTO_ENCERRADO`) | `@ManyToOne` opcional `Categoria`; `@ManyToOne` `Usuario` (organizador); `@OneToMany` `Atividade` |
| **Atividade** | `id`, `titulo`, `tipo` (**String**), `ministrante`, `inicio`, `fim` (`LocalDateTime`), `cargaHoraria` (**BigDecimal**, `precision=5, scale=2`, em horas), `vagas` (**Integer**, obrigatório, `> 0`) | `@ManyToOne` `Evento`; `@OneToMany` `Inscricao` |
| **Inscricao** | `id`, `dataHora`, `presente` (boolean) | `@ManyToOne` `Usuario`; `@ManyToOne` `Atividade`; unicidade para inscrição ativa conforme RN04/RN10 — estratégia de persistência **PENDENTE** |

## Tipos e restrições confirmados

- `Usuario.email` é único (RN01).
- O ciclo principal de `Evento.status` é `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`; o organizador responsável executa as transições (D10/ADR-010).
- “Inscrições iniciadas” e “Inscrições encerradas” são estados do período configurável de inscrição, separados de `Evento.status`; campos e limites do período **PENDENTES** (RN09).
- `Usuario.senha` é armazenada com hash **BCrypt** (RS03). Força do BCrypt: default 10 (ver ADR-006).
- `Usuario.ativo` é boolean; efeito na autenticação **PENDENTE**.
- `Atividade.tipo` é **String livre** (A3).
- `Atividade.cargaHoraria` é **BigDecimal** em horas, escala 2, positivo (A2). Aceita frações como `1.50`, `2.25`.
- `Atividade.vagas` é **Integer obrigatório e finito**, `> 0` (A1). Não há vagas ilimitadas.
- `Inscricao` **não tem** estado “pendente” nem auditoria de quem marcou presença — `presente` é boolean simples. Correção é update trivial.
- Uma pessoa não pode manter duas inscrições ativas na mesma atividade (RN04), mas pode inscrever-se novamente após cancelar (RN10). Como representar cancelamento e unicidade entre histórico e inscrições ativas permanece **PENDENTE**.
- A exclusão de categoria mantém os eventos associados e os deixa sem categoria (RN08). Eventos também podem ser criados sem categoria (RN14); a associação `Evento.categoria` é opcional e tem cardinalidade zero ou um.
- O período de inscrição é configurável (RN09). A entidade a que o período se aplica, seus limites e a regra de inclusão dos instantes permanecem **PENDENTES**.
- Conflito de horário entre atividades não impede inscrição (RN11).
- Presença pode ser marcada em qualquer momento enquanto o evento estiver em `EVENTO_INICIADO` (RN12).
- Publicar evento sem atividades é permitido (RN13).
- Um evento tem **exatamente um** organizador (`@ManyToOne Usuario`), coerente com a matriz de acesso (“Apenas os seus”).
- Uma atividade pertence a **exatamente um** evento (`@ManyToOne Evento`).

## Pendências explícitas neste modelo

- **D10 — `Evento.status`:** o fluxo principal e as transições manuais pelo organizador estão definidos em ADR-010. Reabertura, despublicação e retorno a estados anteriores permanecem **PENDENTES**.
- **Efeito de `Usuario.ativo`:** conta inativa pode autenticar? Encerra sessões ativas? **PENDENTE.**
- **Q16 — período de inscrição:** configurabilidade confirmada; granularidade e limites **PENDENTES**.
- **Q18 — reinscrição após cancelamento:** permitida; representação do cancelamento e restrição de unicidade **PENDENTES**.
- A restrição única estava truncada na especificação (“Restrição única (usuario_id,”). A unicidade para inscrições ativas deve respeitar RN04 e RN10; estratégia de persistência **PENDENTE**.
- **Estratégia de concorrência para reserva de vagas:** RN05 exige bloqueio quando esgotado, mas a restrição única `(usuario_id, atividade_id)` **não** previne duas inscrições concorrentes na última vaga. Estratégia (lock pessimista/otimista, constraint) **PENDENTE** — será implementada na Fase 3.
