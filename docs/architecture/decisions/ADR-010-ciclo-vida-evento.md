# ADR-010 — Ciclo de vida do evento

- **Status:** aceita.
- **Data:** 2026-12-03.
- **Decisão do produto:** responsável pelo produto.

## Contexto

As regras existentes usavam `RASCUNHO`, `PUBLICADO` e `ENCERRADO`, mas o fluxo também precisa distinguir quando o evento está em andamento para permitir marcação de presença. O período configurável de inscrição não deve se confundir com o ciclo de vida do evento.

## Decisão

O ciclo principal de `Evento.status` é:

`RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`

O organizador responsável pelo evento executa as transições do ciclo principal. Despublicar em qualquer estado leva a `RASCUNHO`; reabrir um evento encerrado leva a `PUBLICADO`. “Inscrições iniciadas” e “Inscrições encerradas” descrevem o período configurável próprio de cada atividade e são separados de `Evento.status`.

## Alternativas consideradas

- Manter apenas `RASCUNHO` e `PUBLICADO` — rejeitada porque não distingue evento em andamento e encerrado, necessários para presença (RN12) e certificado (RN07).
- Usar abertura e encerramento das inscrições como estados de `Evento.status` — rejeitada porque o período de inscrição é configurável e independente do estado do evento.

## Consequências

- O domínio deve distinguir evento publicado, em andamento e encerrado.
- Somente o organizador responsável realiza as transições, respeitando o isolamento definido em RS05.
- O organizador responsável pode despublicar em qualquer estado para `RASCUNHO` (RN15) e reabrir `EVENTO_ENCERRADO` para `PUBLICADO` (RN16).
- A página inicial lista somente eventos em `PUBLICADO`; eventos iniciados ou encerrados não são listados (Q34, decisão confirmada em 2026-12-03).
- Cada atividade tem um período de inscrição configurável próprio (Q16), definido pelo organizador responsável; os instantes inicial e final são inclusivos.
