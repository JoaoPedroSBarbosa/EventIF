# Divisão de trabalho — Fase 1

**Status:** aprovado em 2026-12-02.  
**Vigência:** enquanto a Fase 1 estiver em execução.  
**Público-alvo:** desenvolvedores e agentes de IA que atuam nos PRs da Fase 1.  
**Documento irmão:** `phase-1.md` (escopo técnico completo, ordem dos PRs, DoD, riscos).

---

## 1. Papéis

- **Pessoa A** — backend e autenticação.
- **Pessoa B** — infraestrutura, layout e testes.

Se vocês dois preferirem trocar, funciona — desde que a troca seja feita **antes** de qualquer PR da Fase 1 ser iniciado e registrada neste documento.

**Decisão atual:** A = backend/auth, B = infra/layout/testes.

---

## 2. Propriedade de arquivos (regra inviolável)

Cada arquivo tem **um único dono** durante a Fase 1. O dono é o único que abre PR alterando esse arquivo. Se precisar mudar algo do outro, pede por mensagem/issue.

### Pessoa A é dona de:

- `src/main/java/br/edu/eventif/config/SecurityConfig.java`
- `src/main/java/br/edu/eventif/domain/` ou `model/` — **todas** as entidades (`Usuario`, `Perfil`, `Categoria`, `Evento`, `Atividade`, `Inscricao`)
- `src/main/java/br/edu/eventif/repository/` — todos os repositórios
- `src/main/java/br/edu/eventif/service/` — todos os services de auth/cadastro/admin
- `src/main/java/br/edu/eventif/controller/` — controllers de auth/cadastro/admin
- `src/main/java/br/edu/eventif/dto/` — DTOs de auth/cadastro/admin
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/cadastro.html`
- `src/main/resources/templates/admin/**`
- `src/main/resources/application*.properties` (qualquer alteração)
- `pom.xml` (qualquer dependência nova)
- `src/test/java/` — testes correspondentes aos itens acima

### Pessoa B é dona de:

- `.github/workflows/ci.yml`
- `Dockerfile`
- `docker-compose.yml`
- `.env.example`
- `src/main/resources/templates/layout.html`
- `src/main/resources/templates/home.html`
- `src/main/resources/static/**`
- `README.md`
- `docs/planning/phase-1-division.md` (este arquivo)
- `tests/e2e/` (Playwright — a definir local)

### Compartilhado (exige coordenação prévia)

- `AGENTS.md`, `SKILLS.md`
- `docs/requirements/*`, `docs/architecture/*`, `docs/testing/*`
- `docs/planning/phase-1.md`, `docs/planning/roadmap.md`

Qualquer PR que altere esses arquivos deve ser avisado ao outro **antes** de abrir o PR, para que não haja dois PRs abertos sobre o mesmo documento.

---

## 3. Ordem dos PRs por pessoa

### Pessoa A

| Ordem | PR | Entrega | Depende de |
|---|---|---|---|
| 1º | **PR2** | Entidades `Usuario` + `Perfil`, repositórios, `ApplicationRunner` de seed (3 perfis + 3 usuários), testes unit + integração | — |
| 2º | **PR3** | `UserDetailsService`, `BCryptPasswordEncoder`, `SecurityFilterChain` (RS01–RS04), `login.html`, testes MVC + segurança | PR2 |
| 3º | **PR5** | `CadastroController` + `CadastroService` (RN01, RN-L01, RN-L07) + DTO com `@NotBlank`/`@Email` + `cadastro.html` + testes | PR3 + PR4 |
| 4º | **PR6** | `AdminController` (listagem paginada + conceder/retirar organizador) + testes | PR3 + PR4 |

### Pessoa B

| Ordem | PR | Entrega | Depende de |
|---|---|---|---|
| 1º | **PR8** | `Dockerfile`, `docker-compose.yml`, `.env.example` + validar `docker compose up --build` | — |
| 2º | **PR1** | `.github/workflows/ci.yml` + badge no `README.md` | — |
| 3º | **PR4** | `layout.html`, `home.html` mínimo, `nav` com `sec:authorize` | PR3 (A) |
| 4º | **PR7** | Playwright + E2E (cadastro → login → home; cadastro duplicado → erro) | PR5 + PR6 (A) |
| 5º | **PR9** | `README.md` completo RT05 (integrantes, vídeo, pré-requisitos, passo a passo Docker + manual, variáveis, usuários de teste, estrutura de pacotes, extras) | PR7 + PR8 |

### Sincronização

- B começa **PR4** quando A terminar **PR3**.
- B começa **PR7** quando A terminar **PR5** e **PR6**.
- Todo o resto é paralelo.

Nenhum dos dois fica ocioso nos primeiros dias.

---

## 4. Regras de coordenação

1. **Um PR por vez por pessoa.** Se A já tem PR2 aberto, não abre PR3 até o PR2 estar mergeado.
2. **Nunca dois PRs abertos tocando o mesmo arquivo.**
3. **Antes de abrir qualquer PR**, escrever no canal de coordenação (chat, issue, comentário):
   > “Iniciando PRx: [escopo]. Vou tocar em: [lista de arquivos]. Não vou tocar em: [lista de arquivos do outro].”
4. **Revisão cruzada obrigatória** — quem não escreveu, revisa. Sem exceção.
5. **CI verde** antes do merge (a partir do PR1).
6. **Merge com “Squash and merge”** — mantém `main` limpa.
7. **Branch `main` protegida** no GitHub:
   - Settings → Branches → Add rule → `main`
   - “Require pull request before merging”
   - “Require status checks to pass” → job `build` (do PR1)
   - “Require approvals” → 1
8. **Nome do PR:** `[PR2] Entidades Usuario/Perfil + seed`
9. **Descrição do PR:** escopo, arquivos tocados, como testar, print/screenshot se aplicável.
10. **Nunca fazer commit direto em `main`** — mesmo para alteração de uma linha.

---

## 5. Definition of Done (todo PR)

1. Compila (`mvn clean compile`).
2. Testes passam (`mvn test`).
3. Testes novos cobrindo o comportamento novo.
4. Documentação atualizada na mesma alteração (`business-rules.md`, ADRs, `open-questions.md`, `README.md` conforme aplicável).
5. RT01 respeitado: regra de negócio em `*Service`, nunca em controller.
6. RT03 respeitado quando aplicável: `@NotBlank`, `@Email`, `@Positive`.
7. Revisado pela outra pessoa.
8. CI verde.

---

## 6. Instruções para agentes de IA

Se você é um agente de IA atuando em um PR da Fase 1, **antes de qualquer alteração**:

1. **Leia obrigatoriamente:**
   - `AGENTS.md`
   - `SKILLS.md`
   - `docs/planning/phase-1.md`
   - `docs/planning/phase-1-division.md` (este arquivo)
   - `docs/requirements/technical-requirements.md`
   - `docs/requirements/security-requirements.md` (se o PR for de autenticação ou autorização)
   - `docs/requirements/business-rules.md`
   - `docs/architecture/domain-model.md`
   - `docs/requirements/open-questions.md`
   - O(s) ADR(s) relevantes ao PR.

2. **Descubra quem você é no PR:**
   - Se o PR é PR2, PR3, PR5 ou PR6 → você é **Pessoa A**.
   - Se o PR é PR1, PR4, PR7, PR8 ou PR9 → você é **Pessoa B**.

3. **Verifique a seção 2 (Propriedade de arquivos).** Não toque em arquivo que pertence à outra pessoa sem instrução explícita.

4. **Verifique a seção 3 (Ordem dos PRs).** Se a dependência do seu PR não estiver mergeada, **não comece o PR**. Pergunte ao humano.

5. **Siga a seção 5 (DoD).** PR sem teste e sem atualização de documentação não está pronto.

6. **Se detectar conflito** entre o que você foi instruído a fazer e este documento, **sinalize ao humano antes de implementar**. Não decida por conta própria.

7. **Se estiver incerto** sobre uma regra de negócio não coberta por documento, **não invente** — registre a dúvida em `docs/requirements/open-questions.md` (se autorizado) ou pergunte ao humano.

8. **Não introduza dependência nova** em `pom.xml` sem justificar no PR e sem aprovação prévia.

9. **Não implemente requisito de outra fase** (Fase 2+). Se precisar de uma entidade da Fase 2 durante a Fase 1, **pare** e sinalize — não crie entidade antecipadamente.

10. **Nunca toque em:** `.git/`, `target/`, arquivos de outro dono, `SecurityConfig.java` se você for Pessoa B.

---

## 7. Decisões de produto para a Fase 2

O responsável pelo produto respondeu às sete questões originais em 2026-12-03 e confirmou Q33 depois. As respostas estão registradas em `docs/requirements/open-questions.md`, `business-rules.md` e `functional-requirements.md`.

| Questão | Decisão recebida | Estado |
|---|---|---|
| D8 — Exclusão de categoria com eventos | Os eventos permanecem sem categoria. | Resolvida |
| D10 — Estados e transições de evento | `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`; despublicar em qualquer estado leva a `RASCUNHO`, e reabrir evento encerrado leva a `PUBLICADO`. | Resolvida |
| Q8 — Publicação sem atividades | Permitida. | Resolvida |
| Q16 — Período de inscrição | Datas definidas pelo organizador para cada atividade; instantes inicial e final inclusivos. | Resolvida |
| Q17 — Cancelamento de inscrição | Permitido até antes de o evento atingir `EVENTO_ENCERRADO`. | Resolvida |
| Q18 — Reinscrição após cancelamento | Permitida sob as regras da inscrição original; reativa a mesma linha, atualiza data e limpa presença, sem histórico de ciclos anteriores. | Resolvida |
| Q19 — Conflito de horário | Não bloquear inscrições conflitantes. | Resolvida |
| Q20 — Momento de marcar presença | Em qualquer momento enquanto o evento estiver iniciado. | Resolvida |
| Q22 — Presença de inscrição cancelada | Não aparece na lista de presença; presença anterior não conta para certificado e reinscrição começa sem presença. | Resolvida |
| Q33 — Criar evento sem categoria | Permitido; evento pode ter zero ou uma categoria. | Resolvida |
| Q34 — Listar evento iniciado/encerrado na home | Não listar; a home mostra somente eventos `PUBLICADO`. | Resolvida |

D10, Q16, Q17, Q18, Q22, Q33 e Q34 estão resolvidas.

---

## 8. Pontos de contato entre A e B

Os únicos momentos em que A e B precisam conversar antes de codar:

| Momento | Por quê |
|---|---|
| Antes de **B começar PR4** | B precisa que PR3 (A) esteja mergeado para testar `sec:authorize` |
| Antes de **B começar PR7** | B precisa que PR5 e PR6 (A) estejam mergeados para E2E |
| Antes de qualquer PR tocar `pom.xml` | A é dona; B pode precisar de dependência nova (ex.: Playwright) |
| Antes de qualquer PR tocar `application*.properties` | A é dona |
| Antes do **PR9** (README final) | A revisa o README com B — RT05 exige que o README permita “qualquer pessoa subir o projeto” |
| Quando **uma decisão nova** for necessária | A e B registram juntos em `open-questions.md` / `business-rules.md` |

Fora desses pontos, cada um trabalha sem sincronização.

---

## 9. Estado atual (2026-12-03)

- **PR1 — CI:** workflow Maven confirmado pelo responsável pelo projeto. O PR7 acrescentou ao workflow a instalação do Playwright, subida do Compose e execução E2E.
- **PR2, PR3, PR4, PR5, PR6 e PR8:** implementações integradas ao `main`; o ambiente Docker foi usado para executar os fluxos E2E.
- **PR7 — E2E:** testes de cadastro → login → home e e-mail duplicado implementados em `tests/e2e/`; execução local relatada sem erros em 2026-12-03.
- **PR9 — README final:** reservado para o fechamento do projeto (Fase 4), conforme orientação do responsável. Permanecem pendentes os nomes dos integrantes, o link do vídeo e a revisão final de status e instruções.
- As alterações do PR7 e desta atualização documental ainda precisam seguir o fluxo de branch, revisão cruzada e PR; não fazer commit direto em `main`.
- **Fase 2:** as decisões de produto da seção 7 estão resolvidas. O planejamento da implementação está em `phase-2.md` e `phase-2-division.md`; o detalhamento dos critérios de aceitação dos RFs da fase ainda deve preceder a implementação de cada requisito.
