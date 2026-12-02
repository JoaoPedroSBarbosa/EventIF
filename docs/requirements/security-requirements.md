# Requisitos de segurança — eventIF

**Status:** especificação recebida do responsável pelo produto em 2026-12-02.

A proteção é feita no **servidor**. Esconder um botão na tela não conta como segurança.

| ID | Requisito |
|---|---|
| **RS01** | Configuração com `SecurityFilterChain` e página de login própria. |
| **RS02** | `UserDetailsService` que carrega o usuário do banco pelo e-mail. |
| **RS03** | Senhas com `BCryptPasswordEncoder`. |
| **RS04** | Regras por URL: rotas públicas (`/`, `/eventos/**`, `/cadastro`, `/login`); `/organizador/**` só para `ORGANIZADOR`; `/admin/**` só para `ADMIN`; o restante exige login. |
| **RS05** | Organizador só altera os próprios eventos: trocar o id na URL deve resultar em **403**. |
| **RS06** | Participante só vê e cancela as próprias inscrições (o usuário vem da sessão, não do formulário). |
| **RS07** | Menus exibidos conforme o perfil com `sec:authorize`, e um usuário `ADMIN` criado na subida da aplicação. |

## Observações derivadas

- RS01 substitui a configuração provisória `permitAll` do esqueleto. Será implementada junto com RF01/RF02.
- RS02 elimina o aviso “Using generated security password” observado nos logs do esqueleto.
- RS03 fixa **BCrypt** como algoritmo obrigatório. A política de senha (tamanho e complexidade) é definida em **RN-L07** (`docs/requirements/business-rules.md`): mínimo 8 caracteres, sem exigência de complexidade adicional.
- RS05 exige teste de segurança específico: autenticar como organizador A, tentar acessar `/organizador/eventos/{id_de_B}` → esperar 403.
- RS07 implica um `ApplicationRunner` (ou equivalente) que cria o admin inicial se não existir; como as credenciais do admin inicial são obtidas permanece **PENDENTE** (por exemplo, variáveis de ambiente). Ver `docs/planning/phase-1.md`.
- A matriz de acesso e a interpretação de união de perfis estão em `access-matrix.md`.