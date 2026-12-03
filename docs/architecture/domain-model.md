# Modelo de domínio — eventIF

**Status:** modelo revisado em 2026-12-03 após decisões D8, D10, Q16, Q17, Q18, Q22 e Q33; entidades de Categoria, Evento e Atividade iniciadas na implementação F2-1.
**Fonte:** seção “3 Modelo de domínio” do documento de especificação, complementada por decisões D-A1/D-A2/D-A3.

## Entidades

| Entidade | Atributos mínimos | Relacionamentos |
|---|---|---|
| **Usuario** | `id`, `nome`, `email` (único), `senha` (BCrypt), `ativo` | `@ManyToMany` com `Perfil` |
| **Perfil** | `id`, `nome` (`ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR`, `ROLE_ADMIN`) | `@ManyToMany` com `Usuario` |
| **Categoria** | `id`, `nome` (validações ainda **PENDENTES**) | `@OneToMany` com `Evento` |
| **Evento** | `id`, `titulo`, `descricao`, `local`, `dataInicio`, `dataFim` (`LocalDateTime`), `status` (`RASCUNHO`, `PUBLICADO`, `ENCERRADO`) | `@ManyToOne` opcional `Categoria`; `@ManyToOne` `Usuario` (organizador); `@OneToMany` `Atividade` |
| **Atividade** | `id`, `titulo`, `tipo` (`TipoAtividade`: `PALESTRA`, `MINICURSO`, `OFICINA`), `ministrante`, `inicio`, `fim`, `inicioInscricao`, `fimInscricao` (`LocalDateTime`), `cargaHoraria` (**BigDecimal**, `precision=5, scale=2`, em horas), `vagas` (**Integer**, obrigatório, `> 0`) | `@ManyToOne` `Evento`; `@OneToMany` `Inscricao` (implementação prevista na Fase 3) |
| **Inscricao** | `id`, `dataHora`, `status` (`ATIVA`, `CANCELADA`), `presente` (boolean) | `@ManyToOne` `Usuario`; `@ManyToOne` `Atividade`; restrição única `(usuario_id, atividade_id)` |

## Tipos e restrições confirmados

- `Usuario.email` é único (RN01).
- O ciclo principal de `Evento.status` é `RASCUNHO` → `PUBLICADO` → `ENCERRADO`; o organizador responsável executa as transições (D10/ADR-010). A entidade usa o enum Java `StatusEvento` e inicia em `RASCUNHO`.
- “Inscrições iniciadas” e “Inscrições encerradas” descrevem o período próprio de cada `Atividade`, com datas definidas pelo organizador responsável pelo evento e separado de `Evento.status`; início e fim são inclusivos (RN09). A implementação representa os limites como `LocalDateTime inicioInscricao` e `LocalDateTime fimInscricao`.
- `Usuario.senha` é armazenada com hash **BCrypt** (RS03). Força do BCrypt: default 10 (ver ADR-006).
- `Usuario.ativo` é boolean; efeito na autenticação **PENDENTE**.
- `Atividade.tipo` é o enum `TipoAtividade` (`PALESTRA`, `MINICURSO`, `OFICINA`), persistido como texto com `@Enumerated(EnumType.STRING)`. Na conversão dos valores legados, correspondências por palavra-chave são preservadas; valores sem correspondência viram `OFICINA`, conforme decisão do responsável.
- `Atividade.cargaHoraria` é **BigDecimal** em horas, escala 2, positivo (A2); a entidade aplica `@Positive` e `precision=5, scale=2`. Aceita frações como `1.50`, `2.25`.
- `Atividade.vagas` é **Integer obrigatório e finito**, `> 0` (A1); a entidade aplica `@NotNull` e `@Positive`. Não há vagas ilimitadas.
- `Inscricao` não tem estado “pendente” nem auditoria de quem marcou presença — `presente` é boolean simples. Correção é update trivial. O estado de inscrição é `ATIVA` ou `CANCELADA`.
- Há uma única linha por `(usuario_id, atividade_id)`. Ao cancelar, o estado passa a `CANCELADA`; ao reinscrever, após as validações da inscrição original, a mesma linha é reativada, `dataHora` é atualizada e `presente` volta a `false` (RN04/RN10). Ciclos anteriores de cancelamento/reinscrição não são mantidos.
- A exclusão de categoria mantém os eventos associados e os deixa sem categoria (RN08). Eventos também podem ser criados sem categoria (RN14); a associação `Evento.categoria` é opcional e tem cardinalidade zero ou um.
- A exclusão de um evento exclui suas atividades e inscrições associadas, ativas ou canceladas; excluir uma atividade também exclui suas inscrições (RN18/ADR-011). Esses dados não são mantidos como histórico.
- A capacidade de uma atividade não pode ser reduzida abaixo do número de inscrições ativas (RN19).
- Inscrição e reinscrição bloqueiam a linha da atividade, contam inscrições ativas e persistem dentro da mesma transação; a constraint única por usuário/atividade também protege contra duplicidade (RN20/ADR-012).
- Cada atividade tem período de inscrição próprio, com datas definidas pelo organizador responsável pelo evento (RN09). O período aceita inscrições nos instantes inicial e final, inclusive.
- Cancelamento de inscrição é permitido somente antes do início da atividade (RN06). Reinscrição segue as regras da inscrição original (RN10).
- Inscrições canceladas não aparecem na lista de presença e eventual presença anterior não conta para certificado. Após reinscrição, a presença começa como `false` (RN17).
- Conflito de horário entre atividades não impede inscrição (RN11).
- Presença pode ser marcada sem restrição temporal por estado do evento (RN12).
- Publicar evento sem atividades é permitido (RN13).
- Um evento tem **exatamente um** organizador (`@ManyToOne Usuario`), coerente com a matriz de acesso (“Apenas os seus”).
- Uma atividade pertence a **exatamente um** evento (`@ManyToOne Evento`).
- As entidades `Categoria`, `Evento` e `Atividade` e seus repositórios foram iniciados na F2-1. O seed de exemplo está limitado ao perfil `dev`; a validação de nome de categoria segue **PENDENTE**.

## Pendências explícitas neste modelo

- **D10 — `Evento.status`:** o fluxo principal, despublicação para `RASCUNHO` a partir de qualquer estado e reabertura de `ENCERRADO` para `PUBLICADO` estão definidos em ADR-010.
- **Efeito de `Usuario.ativo`:** conta inativa pode autenticar? Encerra sessões ativas? **PENDENTE.**
- **Q16 — período de inscrição:** resolvida; datas definidas pelo organizador responsável por atividade e limites inclusivos (RN09). A representação adotada é `inicioInscricao`/`fimInscricao` como `LocalDateTime`.
- Q18 e Q22 estão resolvidas: ver RN10/RN17 e a decisão registrada acima.
- A restrição única estava truncada na especificação (“Restrição única (usuario_id,”); foi definida como `(usuario_id, atividade_id)`, compatível com a linha única reativável por participante/atividade.
- **Estratégia de concorrência para reserva de vagas:** definida em RN20/ADR-012; a implementação e os testes concorrentes com MySQL permanecem para a Fase 3.
