# ADR-009 — Eventos permanecem sem categoria após exclusão

- **Status:** aceita.
- **Data:** 2026-12-03.
- **Decisão do produto:** responsável pelo produto.

## Contexto

Uma categoria pode estar associada a vários eventos. O comportamento ao excluir uma categoria com eventos associados estava pendente (D8) e afeta a integridade do modelo de domínio.

## Decisão

Ao excluir uma categoria, os eventos associados permanecem no sistema e ficam sem categoria. A exclusão não deve remover os eventos.

## Alternativas consideradas

- Impedir a exclusão enquanto houver eventos associados.
- Excluir também os eventos associados.
- Manter os eventos e remover sua associação com a categoria (**escolhida pelo produto**).

## Consequências

- A associação de um evento com categoria precisa aceitar ausência após a exclusão da categoria.
- Eventos novos também podem ser criados sem categoria (Q33, decisão confirmada em 2026-12-03).
- O comportamento de exclusão deve ser implementado sem cascata de remoção dos eventos.
