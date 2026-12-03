# ADR-011 — Exclusão de evento e atividades associadas

- **Status:** aceita.
- **Data:** 2026-12-03.
- **Decisão do produto:** responsável pelo produto.

## Contexto

RF05 exige operações CRUD para os eventos do organizador. Um evento contém atividades e sua exclusão precisa ter um comportamento definido para esses registros.

## Decisão

Ao excluir um evento, o sistema também exclui todas as atividades associadas (RN18). A operação é exclusiva do organizador responsável pelo evento.

As inscrições vinculadas às atividades excluídas também são apagadas, sejam `ATIVA` ou `CANCELADA`. Excluir uma atividade individual também apaga suas inscrições.

## Consequências

- A exclusão deve ocorrer em uma transação e apagar as atividades antes do evento, preservando a integridade referencial.
- Inscrições e presença associadas são removidas em cascata lógica junto com a atividade; não há histórico de participação após a exclusão.
- A confirmação da exclusão deve comunicar que inscrições associadas também serão removidas.
