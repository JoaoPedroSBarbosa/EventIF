# ADR-005 — Modelo de domínio mínimo

**Status:** aceita, atualizada em 2026-12-03 após D10, Q16, Q17, Q18, Q22 e Q33.
**Data da decisão original:** 2026-12-02

## Contexto e problema
A especificação recebida define um modelo mínimo de 6 entidades JPA. Atributos e cardinalidades podem ser refinados conforme decisões de produto registradas.

## Decisão
Adotar o modelo registrado em `docs/architecture/domain-model.md`, com:
- `Usuario` `@ManyToMany` `Perfil`.
- `Categoria` `@OneToMany` `Evento` (um evento pode ter zero ou uma categoria, conforme Q33; eventos permanecem sem categoria após exclusão, ADR-009).
- `Evento` `@ManyToOne` opcional `Categoria`, `@ManyToOne` `Usuario` (organizador), `@OneToMany` `Atividade`.
- `Atividade` `@ManyToOne` `Evento`, `@OneToMany` `Inscricao`.
- `Inscricao` `@ManyToOne` `Usuario`, `@ManyToOne` `Atividade`, com estado `ATIVA`/`CANCELADA` e restrição única `(usuario_id, atividade_id)`. Cancelar muda o estado; reinscrever reativa a mesma linha, atualiza `dataHora` e limpa `presente`. O histórico de ciclos anteriores não é mantido (Q18/Q22).

## Alternativas consideradas
- Evento com múltiplas categorias (`@ManyToMany`) — descartada; o modelo especifica `@ManyToOne` opcional (zero ou uma categoria).
- Organizador como coleção — descartada; o modelo especifica um único organizador por evento.
- Histórico de cada ciclo de inscrição em entidade separada — descartado; um campo de estado em `Inscricao` atende ao escopo acordado sem conservar ciclos anteriores.

## Consequências positivas
- Modelo simples, alinhado ao escopo acadêmico.
- A restrição única por participante/atividade impede duplicidade; RN10 permite reinscrição reativando a linha.
- Cancelamento tira a inscrição da presença e invalida presença anterior para certificado (RN17).

## Consequências negativas
- Os ciclos anteriores de cancelamento/reinscrição não ficam disponíveis para auditoria; essa limitação foi aceita no modelo.
- A estratégia de concorrência para impedir esgotamento de vagas foi definida em RN20/ADR-012; a implementação e validação permanecem na Fase 3.
- Fluxos como “pendente de aprovação” exigirão evolução do modelo, mas não estão no escopo atual.

## Observações
- Tipos de `Atividade` já resolvidos e registrados em `domain-model.md`:
  - `vagas`: `Integer` obrigatório, `> 0`.
  - `cargaHoraria`: `BigDecimal` em horas, escala 2.
  - `tipo`: enum `TipoAtividade` (`PALESTRA`, `MINICURSO`, `OFICINA`) persistido como string.
- D10: ciclo principal de estado e transições pelo organizador estão registrados em ADR-010.
- Estratégia de concorrência para vagas sob carga definida em ADR-012 (implementação na Fase 3).
