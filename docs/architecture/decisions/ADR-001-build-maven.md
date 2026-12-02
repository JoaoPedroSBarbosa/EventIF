# ADR-001 — Ferramenta de build: Maven

**Status:** aceita  
**Data:** 2026-12-02

## Contexto e problema
O projeto eventIF precisa de uma ferramenta de build compatível com Java 21, Spring Boot 3.x e integração com pipeline de CI. A decisão estava em aberto entre Maven e Gradle.

## Decisão
Adotar **Maven** como ferramenta de build oficial do projeto.

## Alternativas consideradas
- **Gradle:** descartado nesta decisão.
- **Maven:** escolhido.

## Consequências positivas
- Estrutura de projeto padronizada e amplamente conhecida.
- Ciclo de build declarativo via `pom.xml`.
- Boa integração com Spring Boot e plugins de teste.

## Consequências negativas
- Menor flexibilidade de customização em relação ao Gradle.

## Observações pendentes
- Versão do Maven.
- Uso ou não de Maven Wrapper.
- Configuração de plugins e perfis será definida na criação do esqueleto do projeto.