# Questões em aberto — eventIF

**Status:** parcialmente resolvidas em 2026-12-03.
**Legenda:** ✅ resolvida · 🟡 parcialmente resolvida · 🔴 aberta.

## Acesso e permissões
1. ✅ Conta pode acumular `PARTICIPANTE` e `ORGANIZADOR`? — **Sim**, via `@ManyToMany` (ADR-004).
2. ✅ Administrador pode atuar como participante ou organizador? — **Sim**, permissões = união dos perfis.
3. ✅ Organizador gerencia eventos próprios ou de outros? — **Somente os próprios** (RS05).
4. ✅ Como criar o primeiro administrador? — **`ApplicationRunner` na subida** com env vars (`ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME`) e defaults de dev. Mesmo usuário do RT04 (`admin@eventif.local` / `changeme`).

## Categorias e eventos
5. ✅ Um evento tem uma ou várias categorias? — **Exatamente uma** (ADR-005).
6. ✅ Campos obrigatórios de evento — confirmados (ver `domain-model.md`).
7. 🔴 Transições de estado permitidas — básicas inferidas; reabertura, despublicação e publicação sem atividades **abertas**.
8. 🔴 É permitido publicar evento sem atividades?
9. 🔴 O que acontece com eventos quando uma categoria é excluída?

## Atividades e inscrições
10. ✅ Vagas — obrigatórias e finitas (A1).
11. ✅ Campos da atividade — confirmados (ver `domain-model.md`); `tipo` String, `cargaHoraria` BigDecimal.
12. ✅ Múltiplas atividades do mesmo evento? — **Sim**.
13. ✅ Inscrição imediata? — **Sim**.
14. ✅ Bloquear inscrição sem vagas? — **Sim** (RN05).
15. 🔴 Como evitar condição de corrida na última vaga? (Fase 3)
16. 🟡 Período de inscrição — RN03 restringe a `PUBLICADO`; regra sobre “antes do início” aberta.
17. ✅ Cancelamento até o início da atividade (RN06).
18. 🔴 Inscrição cancelada pode ser refeita?
19. 🔴 Impedir inscrição com conflito de horário?

## Presença
20. 🔴 Em que momento marcar presença?
21. ✅ Presença pode ser corrigida — boolean simples.
22. 🔴 O que acontece com presença de inscrição cancelada?
23. ✅ Auditoria de quem marcou — **não**.

## Certificados
24. 🟡 Consolidação do certificado — RN07 exige presença ≥ 1; layout/consolidação abertos.
25. ✅ Carga horária = soma das `cargaHoraria` com presença (RN-L06).
26. ✅ Sem carga horária mínima.
27. 🔴 Código único / página pública de validação?
28. 🟡 Reimpressão — RN07 restringe a `ENCERRADO`; política de reimpressão aberta.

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
- ✅ **RT02 — `findByStatus` + paginação:** satisfeitos por RF09 (Fase 2). Sem implementação artificial.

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
- 🔴 Estratégia de concorrência para reserva de vagas (Fase 3).
- 🔴 Integrantes do projeto e link do vídeo no `README` — a preencher pelo grupo (RT05).

## Como encerrar uma questão
1. Atualizar `business-rules.md` ou `technical-requirements.md` (novas regras/requisitos).
2. Registrar em `docs/architecture/decisions/` quando impactar arquitetura.
3. Marcar como resolvida neste documento.
4. Definir critérios de aceitação e testes relacionados.
