# Modelo de domínio — eventIF

**Status:** especificação recebida do responsável pelo produto em 2026-12-02, com tipos de `Atividade` refinados em 2026-12-02.  
**Fonte:** seção “3 Modelo de domínio” do documento de especificação, complementada por decisões D-A1/D-A2/D-A3.

## Entidades

| Entidade | Atributos mínimos | Relacionamentos |
|---|---|---|
| **Usuario** | `id`, `nome`, `email` (único), `senha` (BCrypt), `ativo` | `@ManyToMany` com `Perfil` |
| **Perfil** | `id`, `nome` (`ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR`, `ROLE_ADMIN`) | `@ManyToMany` com `Usuario` |
| **Categoria** | `id`, `nome` | `@OneToMany` com `Evento` |
| **Evento** | `id`, `titulo`, `descricao`, `local`, `dataInicio`, `dataFim`, `status` | `@ManyToOne` `Categoria`; `@ManyToOne` `Usuario` (organizador); `@OneToMany` `Atividade` |
| **Atividade** | `id`, `titulo`, `tipo` (**String**), `ministrante`, `inicio`, `fim` (`LocalDateTime`), `cargaHoraria` (**BigDecimal**, `precision=5, scale=2`, em horas), `vagas` (**Integer**, obrigatório, `> 0`) | `@ManyToOne` `Evento`; `@OneToMany` `Inscricao` |
| **Inscricao** | `id`, `dataHora`, `presente` (boolean) | `@ManyToOne` `Usuario`; `@ManyToOne` `Atividade`; **restrição única** `(usuario_id, atividade_id)` |

## Tipos e restrições confirmados

- `Usuario.email` é único (RN01).
- `Usuario.senha` é armazenada com hash **BCrypt** (RS03). Força do BCrypt: default 10 (ver ADR-006).
- `Usuario.ativo` é boolean; efeito na autenticação **PENDENTE**.
- `Atividade.tipo` é **String livre** (A3).
- `Atividade.cargaHoraria` é **BigDecimal** em horas, escala 2, positivo (A2). Aceita frações como `1.50`, `2.25`.
- `Atividade.vagas` é **Integer obrigatório e finito**, `> 0` (A1). Não há vagas ilimitadas.
- `Inscricao` **não tem** estado “pendente” nem auditoria de quem marcou presença — `presente` é boolean simples. Correção é update trivial.
- Restrição única `(usuario_id, atividade_id)` impede dupla inscrição (RN04) no nível do banco.
- Um evento tem **exatamente um** organizador (`@ManyToOne Usuario`), coerente com a matriz de acesso (“Apenas os seus”).
- Uma atividade pertence a **exatamente um** evento (`@ManyToOne Evento`).

## Pendências explícitas neste modelo

- **D10 — `Evento.status`:** valores não enumerados no spec. `RASCUNHO`, `PUBLICADO`, `ENCERRADO` são inferidos de RN-L02, RN-L03 e RN07 + RF06. Transições exatas **PENDENTES**.
- **Efeito de `Usuario.ativo`:** conta inativa pode autenticar? Encerra sessões ativas? **PENDENTE.**
- **D8 — Exclusão de Categoria com eventos associados:** comportamento **PENDENTE**.
- A restrição única estava truncada na especificação (“Restrição única (usuario_id,”). Assumido `(usuario_id, atividade_id)` pelo contexto; confirmado por A1.
- **Estratégia de concorrência para reserva de vagas:** RN05 exige bloqueio quando esgotado, mas a restrição única `(usuario_id, atividade_id)` **não** previne duas inscrições concorrentes na última vaga. Estratégia (lock pessimista/otimista, constraint) **PENDENTE** — será implementada na Fase 3.