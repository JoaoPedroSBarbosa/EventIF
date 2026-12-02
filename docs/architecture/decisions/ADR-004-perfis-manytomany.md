# ADR-004 — Acúmulo de perfis via @ManyToMany

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
A especificação do modelo de domínio define `Usuario @ManyToMany Perfil` e `Perfil @ManyToMany Usuario`. Isso implica que uma conta pode acumular mais de um perfil. A matriz de acesso, por sua vez, descreve permissões por perfil, não por usuário — o que só é coerente se as permissões efetivas forem a união das permissões dos perfis acumulados.

## Decisão
- `Usuario` possui um conjunto de `Perfil` via `@ManyToMany`.
- `Perfil` é uma entidade persistida (não enum em código), com `id` e `nome` (`ROLE_PARTICIPANTE`, `ROLE_ORGANIZADOR`, `ROLE_ADMIN`).
- As permissões efetivas de um usuário são a **união** das permissões de todos os seus perfis, conforme matriz de acesso.

## Alternativas consideradas
- Enum `Perfil` em coluna de `Usuario` — descartada; contraria o modelo.
- Perfil único por conta — descartada; contraria `@ManyToMany`.

## Consequências positivas
- Modelo flexível: uma mesma pessoa pode organizar e participar.
- Autorização por perfil via Spring Security funciona naturalmente com `GrantedAuthorities` derivadas do conjunto.

## Consequências negativas
- Tabela de junção adicional e seed obrigatório dos três perfis na subida da aplicação.
- Testes de autorização precisam cobrir o caso “usuário com múltiplos perfis”.

## Observações
- Seed dos três perfis (PARTICIPANTE, ORGANIZADOR, ADMIN) precisa ocorrer na subida, junto com o `ApplicationRunner` de criação do admin (RS07).
- Modelo registrado em `docs/architecture/domain-model.md`.