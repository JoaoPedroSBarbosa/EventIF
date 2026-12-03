# Requisitos funcionais — eventIF

**Status do documento:** escopo dos 14 RFs confirmado pelo responsável pelo produto em 2026-12-03. Os RFs são obrigatórios. Critérios complementares que não constam na definição fornecida permanecem **PENDENTES** e não devem ser presumidos.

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

### RF03 — CRUD de Categoria
O administrador pode criar, consultar, atualizar e excluir categorias.

**Ator:** administrador. **Regras:** RN08. **Segurança:** RS04.

- **CA03.1** — `ROLE_ADMIN` pode executar o CRUD de Categoria.
- **CA03.2** — Usuário sem `ROLE_ADMIN` não pode executar operações administrativas de categoria.
- **CA03.3** — Ao excluir uma categoria, os eventos associados permanecem e ficam sem categoria (RN08, ADR-009).

Validação do nome, incluindo campo vazio e nomes duplicados, permanece **PENDENTE** (ver `open-questions.md`).

### RF04 — Administração do perfil de organizador
O administrador deve poder listar usuários e conceder ou retirar o perfil de organizador.

**Ator:** administrador.  
**Regras:** RN-L01 (participante padrão). **Segurança:** RS04, RS07.

**Critérios de aceitação:**

- **CA04.1** — `GET /admin/usuarios` lista usuários paginados com nome, email, perfis e status `ativo`.
- **CA04.2** — Admin concede `ROLE_ORGANIZADOR` a um usuário; na próxima autenticação, o usuário tem ambos os perfis e passa a acessar `/organizador/**`.
- **CA04.3** — Admin retira `ROLE_ORGANIZADOR` de um usuário; o usuário volta a ter apenas `PARTICIPANTE` (se aplicável) e perde acesso a `/organizador/**` na próxima autenticação.
- **CA04.4** — Usuário sem `ROLE_ADMIN` acessando `/admin/**` recebe **403** (RS04).

---

## 2. Eventos e atividades — Organizador

### RF05 — CRUD de eventos próprios
O organizador pode criar, consultar, atualizar e excluir seus próprios eventos. O evento recém-criado inicia em `RASCUNHO`.

**Ator:** organizador. **Regras:** RN02, RN14, RN-L02. **Segurança:** RS04, RS05.

- **CA05.1** — O organizador gerencia somente os próprios eventos.
- **CA05.2** — Evento criado inicia em `RASCUNHO`.
- **CA05.3** — Um evento pode ser criado sem categoria ou associado a uma categoria (zero ou uma).
- **CA05.4** — Ao excluir um evento, todas as atividades e inscrições associadas, ativas ou canceladas, também são excluídas (RN18).

### RF06 — Publicar e encerrar evento
O organizador publica e encerra seu evento. Aplicam-se o ciclo e as ações adicionais confirmadas em D10.

**Ator:** organizador responsável pelo evento. **Regras:** RN13, RN15, RN16; ADR-010. **Segurança:** RS05.

- **CA06.1** — Um evento pode ser publicado mesmo sem atividades (Q8/RN13).
- **CA06.2** — O ciclo de estados é `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`, com transições pelo organizador responsável.
- **CA06.3** — O organizador responsável pode despublicar de qualquer estado para `RASCUNHO`; pode reabrir somente evento `EVENTO_ENCERRADO`, levando-o a `PUBLICADO`.
- **CA06.4** — Organizador não gerencia evento de outro usuário (RS05).

### RF07 — CRUD de atividades dentro de um evento
O organizador pode criar, consultar, atualizar e excluir atividades dentro de seus próprios eventos.

**Ator:** organizador. **Regras:** RN02, RN09; A1–A3 no modelo de domínio. **Segurança:** RS05.

- **CA07.1** — A atividade pertence a exatamente um evento; o organizador só gerencia atividades dos próprios eventos.
- **CA07.2** — São aplicadas as restrições confirmadas de datas, vagas positivas, carga horária positiva e tipo como texto livre (RN02 e `domain-model.md`).
- **CA07.3** — Cada atividade tem período próprio de inscrição definido pelo organizador; os instantes inicial e final são inclusivos (RN09). A inscrição em atividade é RF11.
- **CA07.4** — O organizador não pode reduzir as vagas abaixo do número de inscrições ativas da atividade (RN19).
- **CA07.5** — Ao excluir uma atividade, suas inscrições ativas e canceladas também são excluídas (RN18).

### RF08 — Listar inscritos e marcar presença
O organizador lista as pessoas inscritas em uma atividade e marca a presença por checkbox.

**Ator:** organizador responsável pela atividade. **Regras:** RN12, RN17. **Segurança:** RS05.

- **CA08.1** — A lista de presença contém inscrições ativas da atividade; inscrições canceladas não aparecem (RN17).
- **CA08.2** — Organizador pode marcar e corrigir a presença enquanto o evento estiver em `EVENTO_INICIADO` (RN12).
- **CA08.3** — A presença é apresentada e editada como checkbox booleano.

## 3. Inscrições — Participante

### RF09 — Página inicial pública
A página inicial exibe eventos `PUBLICADO`, paginados e com filtro por categoria.

- **CA09.1** — A página inicial é acessível sem autenticação e lista somente eventos `PUBLICADO` (RN-L03/Q34).
- **CA09.2** — A listagem é paginada e permite filtrar por categoria (RT02).

### RF10 — Detalhes do evento
A página pública de detalhes apresenta o evento, suas atividades e as vagas restantes de cada atividade.

- **CA10.1** — A página apresenta os dados do evento e suas atividades.
- **CA10.2** — Para cada atividade, apresenta a quantidade de vagas restantes.
- **CA10.3** — A página de detalhes é pública para eventos publicados, conforme matriz de acesso.

O cálculo de vagas restantes considera inscrições ativas. A integração com inscrições reais depende da implementação de RF11 na Fase 3.

### RF11 — Inscrever-se em uma atividade
O participante pode inscrever-se em uma atividade conforme as regras de disponibilidade, período e estado do evento (RN03–RN05, RN09–RN11).

**Ator:** participante. **Regras:** RN03–RN05, RN09–RN11. **Segurança:** RS04, RS06.

- **CA11.1** — A inscrição é aceita somente para evento `PUBLICADO`, dentro do período inclusivo definido para a atividade e enquanto houver vaga.
- **CA11.2** — Não se permite inscrição duplicada na mesma atividade; inscrição cancelada pode ser reativada sob as mesmas regras, sem presença anterior (RN04/RN10/RN17).
- **CA11.3** — Conflito de horário com outra atividade não bloqueia a inscrição (RN11).
- **CA11.4** — O participante é identificado pela sessão; não é possível inscrever outra pessoa via dados do formulário (RS06).

### RF12 — Cancelar a própria inscrição
O participante pode cancelar a própria inscrição até antes de o evento atingir `EVENTO_ENCERRADO` (RN06). A reinscrição segue RN10.

**Ator:** participante. **Regras:** RN06, RN10, RN17. **Segurança:** RS06.

- **CA12.1** — Só é possível cancelar a própria inscrição e somente antes de o evento atingir `EVENTO_ENCERRADO`.
- **CA12.2** — A inscrição cancelada deixa de aparecer na lista de presença e presença anterior deixa de contar para certificado.

### RF13 — Página “Minhas inscrições”
O participante pode consultar suas inscrições e a presença registrada em cada atividade.

**Ator:** participante. **Segurança:** RS04, RS06.

- **CA13.1** — A página apresenta as inscrições do participante autenticado e a presença correspondente em cada atividade.
- **CA13.2** — O participante não consulta inscrições de outras contas.
- **CA13.3** — A página mostra inscrições ativas e canceladas, identificando claramente o estado atual. Como a mesma linha é reativada em uma reinscrição, ciclos anteriores não são exibidos (RN10).

## 4. Certificados

### RF14 — Certificado
Para evento `EVENTO_ENCERRADO`, o participante elegível tem uma página de certificado imprimível com seu nome, o evento e a carga horária das atividades em que teve presença (RN07, RN-L05 e RN-L06).

- **CA14.1** — O certificado só é disponibilizado para evento `EVENTO_ENCERRADO` e participante com presença em pelo menos uma atividade com inscrição ativa (RN07).
- **CA14.2** — O certificado apresenta nome do participante, identificação do evento e soma da carga horária das atividades com presença válida.
- **CA14.3** — A página oferece uma apresentação adequada para impressão.

## Decisões de produto confirmadas em 2026-12-03

| Questão | Decisão | Requisito relacionado | Detalhes ainda pendentes |
|---|---|---|---|
| D8 | Excluir categoria deixa os eventos associados sem categoria; os eventos permanecem. | RF03 | — |
| D10 | Ciclo principal: `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`, com transições feitas pelo organizador responsável. Despublicar em qualquer estado leva a `RASCUNHO`; reabrir `EVENTO_ENCERRADO` leva a `PUBLICADO`. Estados de inscrição são separados do estado do evento. | RF06 | — |
| Q8 | É permitido publicar evento sem atividades. | RF06, RF09 | — |
| Q16 | O organizador responsável pelo evento define as datas do período de inscrição de cada atividade; os limites inicial e final são inclusivos. | RF11 | — |
| Q17 | O participante pode cancelar a inscrição até antes de o evento atingir `EVENTO_ENCERRADO`. | RF12 | — |
| Q18 | É permitido inscrever-se novamente após cancelar, seguindo as regras da inscrição original; a mesma linha é reativada e não há histórico de ciclos anteriores. | RF12 | — |
| Q19 | Não bloquear inscrição por conflito de horário. | RF11 | — |
| Q20 | Presença pode ser marcada em qualquer momento enquanto o evento estiver em `EVENTO_INICIADO`. | RF08 | — |
| Q22 | Inscrição cancelada não aparece na lista de presença e presença anterior não conta para certificado; reinscrição começa sem presença. | RF08 | — |
| Q33 | Evento pode ser criado sem categoria; associação de zero ou uma categoria. | RF05 | — |
| Q34 | Eventos em andamento ou encerrados não aparecem na página inicial; ela lista somente eventos `PUBLICADO`. | RF09 | — |
| Q15 | A inscrição/reinscrição bloqueia a linha da atividade, conta inscrições ativas e grava dentro da mesma transação; mantém-se a restrição única por participante/atividade. | RF11, RN05 | Testes de concorrência com MySQL na Fase 3 |
| F3 — exclusão com inscrições | Excluir atividade apaga suas inscrições; excluir evento apaga atividades e todas as inscrições associadas, ativas ou canceladas. | RF05, RF07, RN18 | — |
| F3 — vagas | Não permitir reduzir a capacidade abaixo do total de inscrições ativas. | RF07, RN19 | — |
| F3 — “Minhas inscrições” | Exibir registros ativos e cancelados, com estado visível; reinscrição atualiza o mesmo registro e não cria histórico de ciclos. | RF13, RN10 | — |

## 5. Rastreabilidade
Rastreabilidade entre requisitos, regras, segurança e testes é construída durante o detalhamento.
