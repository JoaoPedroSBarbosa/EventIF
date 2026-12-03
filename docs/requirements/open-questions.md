# Questões em aberto — eventIF

**Status:** parcialmente resolvidas em 2026-12-03.
**Legenda:** ✅ resolvida · 🟡 parcialmente resolvida · 🔴 aberta.

## Acesso e permissões
1. ✅ Conta pode acumular `PARTICIPANTE` e `ORGANIZADOR`? — **Sim**, via `@ManyToMany` (ADR-004).
2. ✅ Administrador pode atuar como participante ou organizador? — **Sim**, permissões = união dos perfis.
3. ✅ Organizador gerencia eventos próprios ou de outros? — **Somente os próprios** (RS05).
4. ✅ Como criar o primeiro administrador? — **`ApplicationRunner` na subida** com env vars (`ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME`) e defaults de dev. Mesmo usuário do RT04 (`admin@eventif.local` / `changeme`).

## Categorias e eventos
5. ✅ Um evento tem uma ou várias categorias? — **Zero ou uma**; pode ser criado sem categoria (RN14, ADR-005).
6. ✅ Campos obrigatórios de evento — confirmados (ver `domain-model.md`).
7. ✅ D10 — Ciclo principal de `Evento.status`: `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`, com transições executadas pelo organizador responsável. Despublicar em qualquer estado leva a `RASCUNHO`; reabrir `EVENTO_ENCERRADO` leva a `PUBLICADO` (RN15/RN16, ADR-010).
8. ✅ Q8 — É permitido publicar evento sem atividades? — **Sim** (RN13).
9. ✅ D8 — O que acontece com eventos quando uma categoria é excluída? — **Permanecem sem categoria**; os eventos não são excluídos (RN08).
- 🔴 RF03 — Quais validações se aplicam ao nome da categoria (obrigatoriedade, espaços, duplicidade e comparação sem diferenciar maiúsculas/minúsculas)?
33. ✅ Q33 — Um evento novo pode ser criado sem categoria? — **Sim**; um evento pode ter zero ou uma categoria (RN14). D8 também determina que eventos permanecem sem categoria após a exclusão da sua categoria.
34. ✅ Q34 — Eventos em `EVENTO_INICIADO` ou `EVENTO_ENCERRADO` aparecem na página inicial pública? — **Não**; a página inicial lista somente eventos `PUBLICADO` (RN-L03).
- ✅ RF05 — Exclusão de evento — excluir o evento, suas atividades e todas as inscrições associadas (RN18; decisão do responsável em 2026-12-03).

## Atividades e inscrições
10. ✅ Vagas — obrigatórias e finitas (A1).
11. ✅ Campos da atividade — confirmados (ver `domain-model.md`); `tipo` String, `cargaHoraria` BigDecimal.
12. ✅ Múltiplas atividades do mesmo evento? — **Sim**.
13. ✅ Inscrição imediata? — **Sim**.
14. ✅ Bloquear inscrição sem vagas? — **Sim** (RN05).
15. ✅ Como evitar condição de corrida na última vaga? — bloquear a linha da atividade, contar inscrições ativas e gravar na mesma transação; manter constraint única por participante/atividade (RN20/ADR-012). Testes com MySQL fazem parte da Fase 3.
16. ✅ Q16 — Quem define as datas do período de inscrição e quais são os limites? — **O organizador responsável pelo evento, para cada atividade** (RN09). O período é inclusivo: aceita inscrição no instante inicial e no final (`agora >= inicioInscricao` e `agora <= fimInscricao`).
17. ✅ Cancelamento da inscrição — **Permitido a qualquer momento antes de o evento atingir `EVENTO_ENCERRADO`** (RN06).
18. ✅ Q18 — Inscrição cancelada pode ser refeita? — **Sim, seguindo as mesmas regras e validações da inscrição original** (RN10). Mantém-se uma única linha por participante/atividade; cancelar altera o estado para `CANCELADA`, e reinscrever reativa a linha, atualiza `dataHora` e redefine `presente` como `false`. Ciclos anteriores não são mantidos.
19. ✅ Q19 — Impedir inscrição com conflito de horário? — **Não**; o sistema permite inscrições conflitantes (RN11).
- ✅ RF13 — “Minhas inscrições” mostra inscrições ativas e canceladas, com o estado atual identificado; não há histórico de ciclos de reinscrição.
- ✅ Exclusão de evento/atividade — suas inscrições associadas, ativas ou canceladas, também são excluídas (RN18/ADR-011).
- ✅ Redução de vagas — não pode ficar abaixo do número de inscrições ativas (RN19).

## Presença
20. ✅ Q20 — Em que momento marcar presença? — **Em qualquer momento enquanto o evento estiver em `EVENTO_INICIADO`** (RN12).
21. ✅ Presença pode ser corrigida — boolean simples.
22. ✅ Q22 — O que acontece com presença de inscrição cancelada? — Não aparece na lista de presença e qualquer presença anterior deixa de contar para certificado (RN17). Uma reinscrição inicia sem presença.
23. ✅ Auditoria de quem marcou — **não**.

## Certificados
24. ✅ Consolidação do certificado — Uma página por participante e evento elegível, com nome, título do evento e carga horária total conforme RN07 e RN-L06. A composição visual será desenvolvida em F4-2.
25. ✅ Carga horária = soma das `cargaHoraria` com presença (RN-L06).
26. ✅ Sem carga horária mínima.
27. 🔴 Código único / página pública de validação?
28. ✅ Reimpressão — Permitida enquanto o evento permanecer em `EVENTO_ENCERRADO` e o participante continuar elegível conforme RN07. Dados gerados sob demanda, sem entidade de certificado, PDFs armazenados ou histórico de emissões. Decisão registrada em F4-0 (ver `business-rules.md` e `../planning/phase-4.md`).

## Produto e operação
29. 🔴 Perfil/detalhes públicos de organizador?
30. 🔴 Envio de e-mails?
31. 🔴 Acessibilidade, responsividade, navegadores.
32. 🔴 Privacidade, retenção, exclusão de dados.

## Requisitos técnicos (RTxx — ver `technical-requirements.md`)
- ✅ **RT04 — número de atividades por evento no seed:** mínimo 1. Seed proposto: 2 por evento.
- ✅ **RT04 — status dos eventos de seed:** ambos `PUBLICADO`.
- ✅ **RT04 — senha dos usuários de teste:** `changeme` (mínimo 8, atende RN-L07). Só dev.
- ✅ **RT04 — admin do RS07 = admin do RT04:** sim.
- ✅ **RT04 — seed confirmado no MySQL do Docker (2026-12-03):** 2 categorias, 2 eventos publicados, 4 atividades e usuários nos três perfis (`ROLE_ADMIN`: 1; `ROLE_ORGANIZADOR`: 1; `ROLE_PARTICIPANTE`: 7).
- ✅ **RT02 — `findByStatus` + paginação:** consultas derivadas/paginadas de `EventoRepository` integradas à home e cobertas por testes de integração/MVC em H2 (`mvn -B verify`, 2026-12-03).

## Infraestrutura
- ✅ Política de senha — mínimo 8, sem complexidade (RN-L07).
- ✅ Docker preferencial para subir o projeto (RT05).
- ✅ Imagem base do `Dockerfile` — build com `maven:3.9-eclipse-temurin-21-alpine`, runtime com `eclipse-temurin:21-jre-alpine` (ADR-008).
- ✅ Versão do MySQL no `docker-compose.yml` — `mysql:8.4` (LTS, ADR-008).
- 🔴 Uso de Maven Wrapper (`mvnw`).
- 🔴 Testcontainers para testes de integração com MySQL real.
- ✅ Playwright Test para E2E — pacote isolado em `tests/e2e/`, com Chromium no CI e seleção local de Chrome/Edge por canal (PR7).
- ✅ CI com GitHub Actions — workflow `.github/workflows/ci.yml` com `mvn -B verify` (ADR-007).
- 🔴 Ferramenta de migração de banco (Flyway, Liquibase ou `ddl-auto`). `dev` usa `update` temporariamente (ADR-002).
- ✅ `Usuario.ativo=false` impede novos logins. A mensagem é a mesma das credenciais inválidas.
- 🔴 Revogação de sessões já abertas quando uma conta é desativada.
- ✅ Estratégia de concorrência para reserva de vagas: lock pessimista da atividade + contagem e escrita transacionais (RN20/ADR-012); teste concorrente com MySQL previsto na Fase 3.
- 🔴 Integrantes do projeto e link do vídeo no `README` — a preencher pelo grupo (RT05).

## Como encerrar uma questão
1. Atualizar `business-rules.md` ou `technical-requirements.md` (novas regras/requisitos).
2. Registrar em `docs/architecture/decisions/` quando impactar arquitetura.
3. Marcar como resolvida neste documento.
4. Definir critérios de aceitação e testes relacionados.
