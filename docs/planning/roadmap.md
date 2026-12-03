# Roadmap — eventIF

**Status:** atualizado em 2026-12-03; Fase 2 planejada em `phase-2.md` e `phase-2-division.md`.

## Fases

| Fase | Escopo | Depende de | Divisão |
|---|---|---|---|
| **0** | Alinhamento de decisões pendentes (D3, D4, A1–A3, D21, transições etc.) | — | Ambos |
| **1** | Autenticação e base de segurança: RF01, RF02, RF04, RS01–RS07, Docker, CI, teste mínimo, README (estrutura). **RT parcial:** RT01, RT03, RT05. | Fase 0 parcialmente concluída | A: backend/auth · B: infra/Docker/testes/front |
| **2** | Categorias e eventos: RF03, RF05, RF06, RF07, RF09, RF10. **RT completo:** RT02, RT04. | Fase 1 | A: backend de Evento/Atividade · B: backend de Categoria + Home/Detalhes |
| **3** | Inscrições e presença: RF08, RF11, RF12, RF13 | Fase 2 | A: Inscrição · B: Presença + Minhas inscrições |
| **4** | Certificados e fechamento: RF14, E2E completo, regressão, README final | Fase 3 | Ambos |

O detalhamento e a divisão da Fase 2 estão em `phase-2.md` e `phase-2-division.md`. As decisões de produto listadas para a Fase 2 foram resolvidas; antes de implementar cada requisito, devem ser concluídos seus critérios de aceitação ainda ausentes em `functional-requirements.md`.

## Cobertura dos requisitos técnicos (RT01–RT05)

| RT | Fase de conclusão |
|---|---|
| RT01 (camadas) | Aplicado em todos os PRs desde a Fase 1 |
| RT02 (derivada + paginada) | Fase 2, via RF09 |
| RT03 (Bean Validation) | Parcial na Fase 1 (`@NotBlank`, `@Email`); completo na Fase 2 (`@Positive` em `Atividade.vagas`) |
| RT04 (seed completo) | Parcial na Fase 1 (3 usuários); completo na Fase 2 (categorias, eventos, atividades) |
| RT05 (README) | Estrutura na Fase 1 (PR9); conteúdo completo ao final de cada fase |

## Princípios de coordenação

- **Dono por entidade:** ninguém edita entidade do outro em PR paralelo.
- **PR por RF:** um PR por RF entregue com testes + documentação.
- **Revisão cruzada obrigatória** em PRs que toquem `SecurityConfig`, `Usuario`, `Perfil`, `docker-compose.yml` ou migrations.
- **CI verde** em todo PR antes de merge (a partir do PR1).
- **Documentação na mesma alteração:** business rules, ADRs, open-questions, critérios de aceitação, README atualizados junto ao código.
- **RT01 sempre:** controller → service → repository. Regra de negócio em `*Service`, nunca no controller.

## Fases futuras (após Fase 4)

- RFs adicionais eventualmente definidos pelo produto.
- RNFs mensuráveis (performance, acessibilidade, privacidade).
- Observabilidade, hardening de produção, pipeline de deploy.
