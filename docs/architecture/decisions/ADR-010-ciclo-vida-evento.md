# ADR-010 — Ciclo de vida do evento

**Status:** aceita, alinhada ao requisito do PDF do trabalho.

## Contexto

O requisito define os estados `RASCUNHO`, `PUBLICADO` e `ENCERRADO`. Uma versão anterior do projeto havia acrescentado `EVENTO_INICIADO` para limitar a marcação de presença, criando divergência com o contrato solicitado.

## Decisão

O enum `StatusEvento` contém apenas `RASCUNHO`, `PUBLICADO` e `ENCERRADO`. O fluxo principal é `RASCUNHO` → `PUBLICADO` → `ENCERRADO`; publicar e encerrar são ações do organizador responsável. Permanecem as decisões de produto adicionais já aprovadas: despublicar leva a `RASCUNHO`, e reabrir um evento encerrado leva a `PUBLICADO`. O período de inscrição permanece independente do status do evento.

A marcação de presença continua protegida por propriedade do evento e perfil do organizador. O requisito não define uma janela por estado, portanto não se aplica um estado intermediário para esse fim.

## Compatibilidade

Na inicialização, registros antigos `EVENTO_INICIADO` são convertidos para `PUBLICADO` e `EVENTO_ENCERRADO` para `ENCERRADO`; dados existentes não são removidos.
