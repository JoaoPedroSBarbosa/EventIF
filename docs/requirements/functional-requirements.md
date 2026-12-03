# Requisitos funcionais — eventIF

**Status do documento:** versão inicial, em detalhamento. RF01, RF02 e RF04 possuem critérios de aceitação (Fase 1). Demais RFs aguardam detalhamento. Decisões de produto recebidas em 2026-12-03 estão registradas abaixo e em `business-rules.md`.

**Escopo:** requisitos funcionais RF01–RF14 recebidos para o produto.

## Convenções
- Identificadores RF01–RF14 são estáveis e preservados.
- Critérios de aceitação são identificados como **CAxx** dentro de cada RF.
- Identificadores de regra de negócio (`RNxx`, `RN-Lxx`) e segurança (`RSxx`) são referenciados quando aplicável.

---

## 1. Acesso e administração

### RF01 — Cadastro público de conta
O sistema deve permitir o cadastro público de uma conta com nome, e-mail e senha. Toda conta nova deve receber o perfil `ROLE_PARTICIPANTE`.

**Ator:** visitante.  
**Regras:** RN01, RN-L01, RN-L07. **Segurança:** RS03, RS04.

**Critérios de aceitação:**

- **CA01.1** — Dado que o visitante acessa `GET /cadastro`, então a página é renderizada com formulário (nome, email, senha).
- **CA01.2** — Dado que o visitante envia `POST /cadastro` com nome, email único e senha ≥ 8 caracteres, então uma conta é criada com `ROLE_PARTICIPANTE`, senha armazenada com BCrypt e o visitante é redirecionado para `/login`.
- **CA01.3** — Dado que o visitante envia `POST /cadastro` com email já existente, então a conta não é criada, o sistema retorna a tela de cadastro com a mensagem “E-mail já cadastrado” e status 400.
- **CA01.4** — Dado que o visitante envia `POST /cadastro` com senha menor que 8 caracteres, então a conta não é criada e uma mensagem clara sobre o tamanho mínimo é exibida.
- **CA01.5** — Dado que o visitante envia `POST /cadastro` com nome ou email vazio, então a conta não é criada e mensagens de campo obrigatório são exibidas.
- **CA01.6** — Dado que o visitante envia `POST /cadastro` com email em formato inválido (ex.: sem `@`), então a conta não é criada e uma mensagem clara é exibida.
- **CA01.7** — O formulário de cadastro é acessível sem autenticação (RS04). Nenhum endpoint de cadastro permite atribuir perfil diferente de `PARTICIPANTE` no payload.

### RF02 — Login e logout
O sistema deve oferecer login e logout por formulário próprio.

**Ator:** usuário cadastrado.  
**Regras:** RN-L01. **Segurança:** RS01, RS02, RS03, RS04.

**Critérios de aceitação:**

- **CA02.1** — `GET /login` é acessível sem autenticação e renderiza formulário próprio.
- **CA02.2** — `POST /login` com credenciais válidas autentica o usuário, cria sessão e redireciona para `/`.
- **CA02.3** — `POST /login` com credenciais inválidas retorna a tela de login com mensagem genérica (“Credenciais inválidas”) e status 401/200 — **sem revelar se o email existe**.
- **CA02.4** — Usuário autenticado acessando `GET /login` é redirecionado para `/`.
- **CA02.5** — `POST /logout` encerra a sessão e redireciona para `/login?logout`.
- **CA02.6** — `GET /logout` **não** encerra a sessão (proteção CSRF padrão do Spring Security).
- **CA02.7** — Durante a subida da aplicação, um usuário `ADMIN` é criado a partir de credenciais de configuração se ainda não existir (RS07).

### RF03 — CRUD de categoria
*(mantido como no original; detalhamento pendente — Fase 2.)*

### RF04 — Administração do perfil de organizador
O administrador deve poder listar usuários e conceder ou retirar o perfil de organizador.

**Ator:** administrador.  
**Regras:** RN-L01 (participante padrão). **Segurança:** RS04, RS07.

**Critérios de aceitação:**

- **CA04.1** — `GET /admin/usuarios` lista usuários paginados com nome, email, perfis e status `ativo`.
- **CA04.2** — Admin concede `ROLE_ORGANIZADOR` a um usuário; na próxima autenticação, o usuário tem ambos os perfis e passa a acessar `/organizador/**`.
- **CA04.3** — Admin retira `ROLE_ORGANIZADOR` de um usuário; o usuário volta a ter apenas `PARTICIPANTE` (se aplicável) e perde acesso a `/organizador/**` na próxima autenticação.
- **CA04.4** — Admin não pode retirar seu **próprio** perfil `ROLE_ADMIN`, evitando lockout (mensagem clara; 400). *(Derivado de open-question 4; proposto, aguarda confirmação.)*
- **CA04.5** — Usuário sem `ROLE_ADMIN` acessando `/admin/**` recebe **403** (RS04).

---

## 2. Eventos e atividades — organizador
*(RF05–RF08 mantidos como no original; detalhamento pendente — Fases 2 e 3.)*

## 3. Inscrições e participação
*(RF09–RF13 mantidos como no original; detalhamento pendente — Fases 2 e 3.)*

## 4. Certificados
*(RF14 mantido como no original; detalhamento pendente — Fase 4.)*

## Decisões de produto confirmadas em 2026-12-03

| Questão | Decisão | Requisito relacionado | Detalhes ainda pendentes |
|---|---|---|---|
| D8 | Excluir categoria deixa os eventos associados sem categoria; os eventos permanecem. | RF03 | — |
| D10 | Ciclo principal: `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`, com transições feitas pelo organizador responsável. Despublicar em qualquer estado leva a `RASCUNHO`; reabrir `EVENTO_ENCERRADO` leva a `PUBLICADO`. Estados de inscrição são separados do estado do evento. | RF06 | — |
| Q8 | É permitido publicar evento sem atividades. | RF06, RF09 | Critérios detalhados de publicação e exibição. |
| Q16 | O organizador responsável pelo evento define as datas do período de inscrição de cada atividade. | RF11 | Inclusão dos instantes. |
| Q17 | O participante pode cancelar a inscrição até antes de o evento atingir `EVENTO_ENCERRADO`. | RF12 | — |
| Q18 | É permitido inscrever-se novamente após cancelar, seguindo as regras da inscrição original; a mesma linha é reativada e não há histórico de ciclos anteriores. | RF12 | — |
| Q19 | Não bloquear inscrição por conflito de horário. | RF11 | — |
| Q20 | Presença pode ser marcada em qualquer momento enquanto o evento estiver em `EVENTO_INICIADO`. | RF08 | — |
| Q22 | Inscrição cancelada não aparece na lista de presença e presença anterior não conta para certificado; reinscrição começa sem presença. | RF08 | — |
| Q33 | Evento pode ser criado sem categoria; associação de zero ou uma categoria. | RF05 | — |
| Q34 | Eventos em andamento ou encerrados não aparecem na página inicial; ela lista somente eventos `PUBLICADO`. | RF09 | — |

## 5. Rastreabilidade
Rastreabilidade entre requisitos, regras, segurança e testes é construída durante o detalhamento.
