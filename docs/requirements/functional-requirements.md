# Requisitos funcionais — eventIF

**Status do documento:** versão inicial, em detalhamento  
**Escopo:** requisitos funcionais RF01–RF14 recebidos para o produto.

## Convenções
- Os identificadores RF01–RF14 são estáveis e devem ser preservados.
- A redação abaixo organiza o escopo informado, sem resolver regras que ainda não foram definidas.
- Os requisitos ainda precisam de critérios de aceitação, exceções e validação pelo responsável pelo produto.
- Uma sugestão registrada em outro documento não altera este escopo até ser aprovada.

## 1. Acesso e administração

### RF01 — Cadastro público de conta
O sistema deve permitir o cadastro público de uma conta com nome, e-mail e senha. Toda conta nova deve receber o perfil `ROLE_PARTICIPANTE`.

**Ator:** visitante.  
**Detalhamento pendente:** política de unicidade e validação do e-mail, política de senha, confirmação de cadastro e tratamento de dados inválidos.

### RF02 — Login e logout
O sistema deve oferecer login e logout por formulário próprio.

**Ator:** usuário cadastrado.  
**Detalhamento pendente:** política de sessão, mensagens de erro, redirecionamento após autenticação e comportamento de logout.

### RF03 — CRUD de categoria
O administrador deve poder criar, consultar/listar, atualizar e excluir categorias.

**Ator:** administrador.  
**Detalhamento pendente:** campos da categoria e comportamento ao tentar excluir uma categoria associada a eventos.

### RF04 — Administração do perfil de organizador
O administrador deve poder listar usuários e conceder ou retirar o perfil de organizador.

**Ator:** administrador.  
**Detalhamento pendente:** coexistência de perfis, proteção contra remoção do último administrador e efeitos da retirada do perfil sobre eventos já existentes.

## 2. Eventos e atividades — organizador

### RF05 — CRUD dos próprios eventos
O organizador deve poder criar, consultar, atualizar e excluir seus próprios eventos. Um evento novo deve iniciar no estado `RASCUNHO`.

**Ator:** organizador.  
**Detalhamento pendente:** campos do evento, propriedade/autoria, condições para edição e exclusão e significado de “próprio”.

### RF06 — Publicar e encerrar evento
O organizador deve poder publicar e encerrar um evento.

**Ator:** organizador.  
**Estados mencionados:** `RASCUNHO`, `PUBLICADO` e `ENCERRADO`.  
**Detalhamento pendente:** pré-condições, transições permitidas, possibilidade de reabertura e efeitos sobre inscrições e atividades.

### RF07 — CRUD de atividades
O organizador deve poder criar, consultar, atualizar e excluir atividades dentro de um evento.

**Ator:** organizador.  
**Detalhamento pendente:** campos da atividade, capacidade de vagas, horários, carga horária, conflitos de horário e restrições de edição/exclusão após inscrições.

### RF08 — Listar inscritos e marcar presença
O organizador deve poder listar os inscritos de uma atividade e marcar a presença deles por meio de checkboxes.

**Ator:** organizador.  
**Detalhamento pendente:** quando a presença pode ser alterada, possibilidade de correção, auditoria de alterações e comportamento para inscrições canceladas.

## 3. Inscrições e participação — participante

### RF09 — Página inicial pública
O sistema deve disponibilizar uma página inicial pública com eventos no estado `PUBLICADO`, com paginação e filtro por categoria.

**Ator:** visitante e participante.  
**Detalhamento pendente:** ordenação padrão, tamanho da página, combinação de filtros e comportamento sem resultados.

### RF10 — Detalhes do evento
O sistema deve disponibilizar uma página de detalhes do evento, apresentando suas atividades e as vagas restantes.

**Ator:** visitante e participante.  
**Detalhamento pendente:** informações exibidas, cálculo de vagas restantes, tratamento de capacidade ilimitada e visibilidade de atividades.

### RF11 — Inscrição em atividade
O participante deve poder inscrever-se em uma atividade.

**Ator:** participante autenticado.  
**Detalhamento pendente:** disponibilidade de vagas, duplicidade, período de inscrição, conflitos de horário, elegibilidade e confirmação.

### RF12 — Cancelamento da própria inscrição
O participante deve poder cancelar sua própria inscrição.

**Ator:** participante autenticado.  
**Detalhamento pendente:** prazo para cancelamento, efeitos sobre vagas e presença, e possibilidade de nova inscrição.

### RF13 — Minhas inscrições
O sistema deve disponibilizar ao participante uma página “Minhas inscrições”, mostrando a presença em cada atividade.

**Ator:** participante autenticado.  
**Detalhamento pendente:** agrupamento por evento, ordenação, exibição de inscrições canceladas e estados de presença ainda não registrados.

## 4. Certificados

### RF14 — Certificado de participação
Para um evento no estado `ENCERRADO`, o sistema deve disponibilizar uma página imprimível de certificado contendo o nome do participante, o evento e a carga horária das atividades em que houve presença.

**Ator:** participante autenticado.  
**Detalhamento pendente:** critério de elegibilidade, cálculo e formatação da carga horária, identificação/autenticidade do certificado, acesso e possibilidade de reimpressão.

## 5. Rastreabilidade
A rastreabilidade entre requisitos, casos de uso, implementação e testes será construída durante o detalhamento e o desenvolvimento. Nenhum requisito deve ser marcado como implementado apenas pela existência de uma tela ou endpoint.
