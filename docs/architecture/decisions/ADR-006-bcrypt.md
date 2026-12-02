# ADR-006 — Hash de senhas com BCrypt

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
A especificação de segurança (RS03) e o modelo de domínio (`Usuario.senha (BCrypt)`) exigem armazenamento de senha com hash BCrypt.

## Decisão
Usar `BCryptPasswordEncoder` (Spring Security) para hash e verificação de senhas.

## Alternativas consideradas
- `Argon2PasswordEncoder` — descartado; não foi especificado.
- `Pbkdf2PasswordEncoder` — descartado; não foi especificado.
- Armazenar senha em texto puro — proibido por requisito.

## Consequências positivas
- Alinhado ao padrão do Spring Security.
- Custo de CPU configurável via strength.
- Elimina a auto-configuração de senha aleatória do Spring Boot no startup.

## Consequências negativas
- Nenhuma identificada no escopo atual.

## Observações
- Força do BCrypt (strength) não foi especificada; adotar default 10 se não houver decisão contrária.
- A política de senha é definida em RN-L07 (`docs/requirements/business-rules.md`): mínimo 8 caracteres, sem exigência de complexidade adicional. Este ADR cobre apenas o algoritmo de hash.