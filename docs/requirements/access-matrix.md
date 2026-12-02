# Matriz de acesso — eventIF

**Status:** especificação recebida em 2026-12-02.  
**Regra de interpretação:** um usuário que acumula mais de um perfil tem as permissões como **união** das permissões de cada perfil. Um `ROLE_ADMIN` puro não inscreve; um `ROLE_ORGANIZADOR` puro não inscreve; apenas um usuário que também detém `ROLE_PARTICIPANTE` inscreve-se. Confirmado pelo responsável pelo produto.

| Funcionalidade | Visitante | Participante | Organizador | Admin |
|---|---|---|---|---|
| Ver eventos publicados | Sim | Sim | Sim | Sim |
| Inscrever-se e ver “Minhas inscrições” | Não | Sim | Não | Não |
| Criar e editar eventos e atividades | Não | Não | Apenas os seus | Não |
| Listar inscritos e registrar presença | Não | Não | Apenas os seus | Não |
| Gerenciar categorias e usuários | Não | Não | Não | Sim |

## Notas

- “Apenas os seus” é reforçado por RS05: trocar o id na URL para o de um evento de outro organizador deve resultar em **403**.
- RS06: participante só vê e cancela as próprias inscrições; o usuário é obtido da sessão, nunca do formulário.
- RS04 detalha o mapeamento URL → perfil (ver `security-requirements.md`).
- A forma de acumular perfis (via `@ManyToMany` entre `Usuario` e `Perfil`) está em ADR-004.