# Requisitos de segurança — eventIF

**Status:** especificação recebida do responsável pelo produto em 2026-12-02.

A proteção é feita no **servidor**. Esconder um botão na tela não conta como segurança.

| ID | Requisito |
|---|---|
| **RS01** | Configuração com `SecurityFilterChain` e página de login própria. |
| **RS02** | `UserDetailsService` que carrega o usuário do banco pelo e-mail. |
| **RS03** | Senhas com `BCryptPasswordEncoder`. |
| **RS04** | Regras por URL: rotas públicas (`/`, `/eventos/**`, `/cadastro`, `/login`); `/organizador/**` só para `ORGANIZADOR`; `/admin/**` só para `ADMIN`; `/participante/**` só para `PARTICIPANTE`; o restante exige login. |
| **RS05** | Organizador só altera os próprios eventos: trocar o id na URL deve resultar em **403**. |
| **RS06** | Participante só vê e cancela as próprias inscrições (o usuário vem da sessão, não do formulário). |
| **RS07** | Menus exibidos conforme o perfil com `sec:authorize`, e um usuário `ADMIN` criado na subida da aplicação. |

## Certificado (RF14)

O acesso ao certificado exige o perfil `PARTICIPANTE` (RS04). A identidade é obtida da sessão via `Principal` (RS06). O serviço valida o próprio participante, o estado atual do evento e a presença válida mesmo no acesso direto. Evento inexistente ou participante inelegível recebe `404` genérico e sem dados de certificado. O tratamento de autenticação e o contrato completo estão em [`phase-4.md`](../planning/phase-4.md).

## Observações derivadas

- A PR3 cobre RF02 e RS01–RS04 com login por formulário, sessão, logout por POST, CSRF e autorização por URL.
- A PR3 carrega usuários do banco pelo e-mail normalizado e reutiliza o PasswordEncoder da PR2. Conta inativa, senha incorreta e e-mail desconhecido recebem a mesma mensagem de falha.
- RS03 fixa **BCrypt** como algoritmo obrigatório. A política de senha (tamanho e complexidade) é definida em **RN-L07** (`docs/requirements/business-rules.md`): mínimo 8 caracteres, sem exigência de complexidade adicional.
- RS05 exige teste de segurança específico: autenticar como organizador A, tentar acessar `/organizador/eventos/{id_de_B}` → esperar 403.
- O UsuarioSeedRunner atende à criação do administrador inicial de RS07. A configuração externa usa ADMIN_EMAIL, ADMIN_NAME e ADMIN_PASSWORD. A conta de administrador existente é preservada. A exibição de menus conforme o perfil continua vinculada à entrega de interface.
- A matriz de acesso e a interpretação de união de perfis estão em `access-matrix.md`.