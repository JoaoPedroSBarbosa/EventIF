# ADR-003 — Pacote-base da aplicação: br.edu.eventif

**Status:** aceita  

## Contexto e problema
O esqueleto Maven do Spring Boot precisa de um pacote-base Java válido. O placeholder inicialmente sugerido (`br.edu.if.eventif`) foi rejeitado pelo compilador, pois `if` é palavra reservada da linguagem Java — qualquer arquivo com `package br.edu.if.eventif;` falha com `<identifier> expected` na coluna onde começa o `if`.

## Decisão
Adotar **`br.edu.eventif`** como pacote-base permanente da aplicação.

## Alternativas consideradas
- `br.edu.if.eventif`: inválida em Java (palavra reservada `if`).
- `com.eventif`: descartada por fugir da convenção institucional brasileira de educação.
- Outros domínios institucionais (`br.edu.ifsp`, `br.edu.ifto`, etc.): descartados por vincular o projeto a uma instituição específica.

## Consequências positivas
- Pacote sintaticamente válido, sem segmentos reservados.
- Mantém a convenção brasileira de domínio educacional (`br.edu`).
- Não vincula o projeto a uma instituição específica.
- Estrutura estável para importações em todo o código.

## Consequências negativas
- Renomear o pacote-base depois será trabalhoso; a decisão é tratada como permanente.

## Observações
- A decisão cobre apenas o **pacote-base**. A **organização interna** dos pacotes (agrupamento por camada, por feature, por módulo etc.) permanece **PENDENTE** em `docs/architecture/decisions/README.md` e será decidida quando houver domínio implementado.
- Segmentos de pacote em Java não podem coincidir com palavras reservadas (`if`, `for`, `class`, `new`, `enum`, `record`, `static`, `public`, `void`, `int`, `do`, `try`, `case`, entre outras). Registrado aqui para evitar repetir o erro.