# Divisão de trabalho — Fase 4

**Status:** proposta de divisão entre duas pessoas, registrada em 2026-12-03; a alocação pode ser ajustada pelo responsável ao iniciar cada entrega.
**Plano irmão:** `phase-4.md`.
**Princípio:** primeiro fechar o contrato e a pendência de reimpressão; depois, A é responsável pelo caso de uso e B pela experiência impressa, sem editar os mesmos arquivos em paralelo.

## Responsabilidades

### Pessoa A — regra, persistência e proteção do certificado

- Implementar consulta consolidada de carga horária usando exclusivamente inscrições `ATIVA` com `presente=true`.
- Validar no serviço que o evento existe, pertence ao estado `EVENTO_ENCERRADO` e que o principal autenticado atende RN07.
- Implementar endpoint protegido para o próprio participante; nunca receber identidade de participante do formulário/query string.
- Definir a resposta segura para evento aberto/participante inelegível conforme o contrato F4-0.
- Criar testes unitários e de integração para elegibilidade, cancelamento, presença, soma decimal e estado do evento; testes MVC/segurança para autenticação e isolamento.
- Ser responsável pelos arquivos de serviço, repositório, DTO backend, controller, configuração de segurança e testes correspondentes.

### Pessoa B — interface, impressão e E2E

- Implementar template Thymeleaf do certificado com nome da pessoa, evento e carga horária total conforme o DTO contratado.
- Criar CSS de tela/impressão, ocultando elementos de navegação e controles na impressão.
- Adicionar acesso por evento em “Minhas inscrições”, uma única ação por evento e apenas quando elegível, respeitando o contrato do serviço.
- Escrever E2E cobrindo acesso elegível, tentativa de acesso sem elegibilidade/evento encerrado, e apresentação/acionamento da impressão quando verificável pelo navegador.
- Atualizar documentação de uso visual e capturas/instruções, sem adicionar código de validação, QR code ou novas regras.
- Ser responsável pelos templates Thymeleaf, CSS do certificado, ajustes de apresentação da lista e testes E2E; não editar o controller ou serviço de A.

### Compartilhado

- F4-0: confirmar reimpressão e aprovar rota, DTO, origem do link, tratamento de não elegibilidade e critérios de aceitação.
- F4-3: testar regressão, revisar código cruzado, atualizar documentação e verificar CI.
- PR9 fica para o fechamento final, incluindo integrantes e vídeo, conforme a decisão já registrada.

## Ordem e paralelismo

| Ordem | Entrega | Responsável | Paralelismo |
|---|---|---|---|
| 1 | **F4-0 — Decisão e contrato** | A + B | Sequencial; bloqueia implementação dependente |
| 2a | **F4-1 — Regra e endpoint** | A | Pode ocorrer em paralelo com a estrutura visual após F4-0 |
| 2b | **F4-2 — Template e acesso visual** | B | Pode preparar template com DTO/rota acordados; integração real depende de F4-1 |
| 3 | **F4-3 — Integração, revisão, E2E e fechamento** | A + B | Após F4-1 e F4-2 |

## Fronteiras de integração

- A publica um DTO de view e contrato de elegibilidade; B usa apenas os atributos acordados, sem acessar entidades JPA no template.
- A mantém a propriedade de serviço, repositório, controller e regras. B mantém a propriedade do template e dos cenários E2E.
- A decisão de reimpressão precisa estar registrada em `business-rules.md` e `open-questions.md` antes de finalizar F4-1.
- Qualquer mudança em `pom.xml`, `SecurityConfig` ou no esquema exige dono único e coordenação prévia.
- Cada entrega registra RF/CA, arquivos alterados, testes executados, documentação e limitações.
