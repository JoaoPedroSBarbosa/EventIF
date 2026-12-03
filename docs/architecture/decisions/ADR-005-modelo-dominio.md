# ADR-005 — Modelo de domínio mínimo

**Status:** aceita, atualizada em 2026-12-03 após D10, Q18 e Q33.
**Data da decisão original:** 2026-12-02

## Contexto e problema
A especificação recebida define um modelo mínimo de 6 entidades JPA. Atributos e cardinalidades podem ser refinados conforme decisões de produto registradas.

## Decisão
Adotar o modelo registrado em `docs/architecture/domain-model.md`, com:
- `Usuario` `@ManyToMany` `Perfil`.
- `Categoria` `@OneToMany` `Evento` (um evento pode ter zero ou uma categoria, conforme Q33; eventos permanecem sem categoria após exclusão, ADR-009).
- `Evento` `@ManyToOne` opcional `Categoria`, `@ManyToOne` `Usuario` (organizador), `@OneToMany` `Atividade`.
- `Atividade` `@ManyToOne` `Evento`, `@OneToMany` `Inscricao`.
- `Inscricao` `@ManyToOne` `Usuario`, `@ManyToOne` `Atividade`; um participante pode reinscrever-se após cancelar (Q18). A estratégia para registrar cancelamento e garantir unicidade apenas entre inscrições ativas permanece **PENDENTE**.

## Alternativas consideradas
- Evento com múltiplas categorias (`@ManyToMany`) — descartada; o modelo especifica `@ManyToOne` opcional (zero ou uma categoria).
- Organizador como coleção — descartada; o modelo especifica um único organizador por evento.
- Estado de inscrição como entidade separada — descartada; o modelo só tem `presente` boolean.

## Consequências positivas
- Modelo simples, alinhado ao escopo acadêmico.
- RN04 impede inscrições ativas duplicadas; RN10 permite reinscrição após cancelamento.

## Consequências negativas
- A estratégia de persistência de cancelamento/reinscrição precisa suportar o histórico e a unicidade de inscrições ativas; permanece **PENDENTE**.
- A estratégia de concorrência para impedir esgotamento de vagas sob carga permanece **PENDENTE** (RN05/Fase 3).
- Sem status de inscrição, fluxos como “pendente de aprovação” ficam inviáveis sem migração — mas não estão no escopo.

## Observações
- Tipos de `Atividade` já resolvidos e registrados em `domain-model.md`:
  - `vagas`: `Integer` obrigatório, `> 0`.
  - `cargaHoraria`: `BigDecimal` em horas, escala 2.
  - `tipo`: `String` livre.
- D10: ciclo principal de estado e transições pelo organizador estão registrados em ADR-010.
- Estratégia de concorrência para vagas sob carga **PENDENTE** (Fase 3).
