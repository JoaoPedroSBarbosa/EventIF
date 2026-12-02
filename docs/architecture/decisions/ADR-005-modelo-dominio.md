# ADR-005 — Modelo de domínio mínimo

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
A especificação recebida define um modelo mínimo de 6 entidades JPA com relacionamentos obrigatórios. Atributos podem ser acrescentados, mas os relacionamentos não.

## Decisão
Adotar o modelo registrado em `docs/architecture/domain-model.md`, com:
- `Usuario` `@ManyToMany` `Perfil`.
- `Categoria` `@OneToMany` `Evento` (um evento pertence a exatamente uma categoria).
- `Evento` `@ManyToOne` `Categoria`, `@ManyToOne` `Usuario` (organizador), `@OneToMany` `Atividade`.
- `Atividade` `@ManyToOne` `Evento`, `@OneToMany` `Inscricao`.
- `Inscricao` `@ManyToOne` `Usuario`, `@ManyToOne` `Atividade`, restrição única `(usuario_id, atividade_id)`.

## Alternativas consideradas
- Evento com múltiplas categorias (`@ManyToMany`) — descartada; o modelo especifica `@ManyToOne`.
- Organizador como coleção — descartada; o modelo especifica um único organizador por evento.
- Estado de inscrição como entidade separada — descartada; o modelo só tem `presente` boolean.

## Consequências positivas
- Modelo simples, alinhado ao escopo acadêmico.
- Restrição única na `Inscricao` impede dupla inscrição (RN04) no nível do banco.

## Consequências negativas
- A restrição única `(usuario_id, atividade_id)` **não** impede, por si só, esgotamento de vagas sob concorrência. Requer estratégia de lock/optimistic locking a ser definida quando RN05 for implementada.
- Sem status de inscrição, fluxos como “pendente de aprovação” ficam inviáveis sem migração — mas não estão no escopo.

## Observações
- Tipos de `Atividade` já resolvidos e registrados em `domain-model.md`:
  - `vagas`: `Integer` obrigatório, `> 0`.
  - `cargaHoraria`: `BigDecimal` em horas, escala 2.
  - `tipo`: `String` livre.
- Transições de `Evento.status` ainda **PENDENTES** (D10).
- Estratégia de concorrência para vagas sob carga **PENDENTE** (Fase 3).