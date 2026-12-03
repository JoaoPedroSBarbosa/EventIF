# Divisão de trabalho — Fase 4

**Status:** a pessoa responsável pela Fase 4 assume F4-0 a F4-3. As frentes abaixo organizam o trabalho por entrega.
**Plano irmão:** `phase-4.md`.
**Princípio:** revisar o contrato F4-0 antes de iniciar F4-1. A integração da tela depende da entrega do caso de uso e do endpoint.

## Responsabilidades

### F4-1 — regra, persistência e proteção do certificado

- Implementar consulta consolidada de carga horária usando exclusivamente inscrições `ATIVA` com `presente=true`.
- Validar no serviço que o evento existe, pertence ao estado `EVENTO_ENCERRADO` e que o principal autenticado atende RN07.
- Implementar endpoint protegido para o próprio participante; nunca receber identidade de participante do formulário/query string.
- Aplicar a resposta genérica de recurso não encontrado conforme o contrato F4-0.
- Criar testes unitários e de integração para elegibilidade, cancelamento, presença, soma decimal e estado do evento; testes MVC/segurança para autenticação e isolamento.
- Ser responsável pelos arquivos de serviço, repositório, DTO backend, controller, configuração de segurança e testes correspondentes.

### F4-2 — interface, impressão e E2E

- Implementar template Thymeleaf do certificado com nome da pessoa, evento e carga horária total conforme o DTO contratado.
- Criar CSS de tela/impressão, ocultando elementos de navegação e controles na impressão.
- Adicionar acesso por evento em “Minhas inscrições”, uma única ação por evento e apenas quando elegível, respeitando o contrato do serviço.
- Escrever E2E cobrindo acesso elegível, tentativa de acesso sem elegibilidade/evento encerrado, e apresentação/acionamento da impressão quando verificável pelo navegador.
- Atualizar documentação de uso visual e capturas/instruções, sem adicionar código de validação, QR code ou novas regras.
- Ser responsável pelos templates Thymeleaf, CSS do certificado, ajustes de apresentação da lista e testes E2E.

### Contrato e fechamento

- F4-0: contrato de reimpressão, rota, DTO, origem do link, tratamento de inelegibilidade e verificação dos critérios registrados no plano.
- F4-3: testar regressão, revisar código cruzado, atualizar documentação e verificar CI.
- PR9 fica para o fechamento final, incluindo integrantes e vídeo, conforme a decisão já registrada.

## Ordem e paralelismo

| Ordem | Entrega | Responsável | Paralelismo |
|---|---|---|---|
| 1 | **F4-0 — Decisão e contrato** | Responsável pela Fase 4 | Sequencial; bloqueia implementação dependente |
| 2a | **F4-1 — Regra e endpoint** | Responsável pela Fase 4 | Pode ocorrer em paralelo com a estrutura visual após F4-0 |
| 2b | **F4-2 — Template e acesso visual** | Responsável pela Fase 4 | Pode preparar template com DTO/rota acordados; integração real depende de F4-1 |
| 3 | **F4-3 — Integração, revisão, E2E e fechamento** | Responsável pela Fase 4 | Após F4-1 e F4-2 |

## Fronteiras de integração

- F4-1 entrega o DTO e a regra de elegibilidade. F4-2 usa os atributos do DTO no template, sem acessar entidades JPA.
- A decisão de reimpressão está registrada em `business-rules.md` e `open-questions.md`.
- Cada entrega registra RF/CA, arquivos alterados, testes executados, documentação e limitações.
