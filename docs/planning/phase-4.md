# Plano de execução — Fase 4: certificados e fechamento

**Status:** contrato F4-0 formalizado para revisão. O RF14 e as regras base permanecem aprovados. F4-1, F4-2 e F4-3 aguardam execução.
**Dependências:** Fase 3 integrada e validada; modelo `Inscricao` e presença disponíveis.
**Divisão:** `phase-4-division.md`.

## Escopo

- **RF14:** disponibilizar ao participante elegível uma página de certificado imprimível para um evento `EVENTO_ENCERRADO`.
- Exibir nome do participante, identificação do evento e carga horária total das atividades com presença válida.
- Disponibilizar o acesso a partir de “Minhas inscrições”, somente para evento encerrado e quando o participante for elegível.
- Validar no serviço o estado do evento, a identidade da sessão e a elegibilidade, mesmo se a URL for acessada diretamente.
- Cobrir regras com testes unitários/integração, MVC/segurança e E2E; atualizar rastreabilidade e instruções.
- Permitir reimpressão sob demanda enquanto o evento permanecer encerrado e o participante continuar elegível.

## Critérios de aceitação já aprovados

- **CA14.1:** certificado apenas para evento `EVENTO_ENCERRADO` e participante com presença em pelo menos uma atividade associada a inscrição `ATIVA` (RN07/RN17).
- **CA14.2:** apresenta nome do participante, identificação do evento e soma da carga horária das atividades cuja inscrição esteja `ATIVA` e `presente=true` (RN-L05/RN-L06).
- **CA14.3:** oferece página adequada para impressão.
- Identidade do participante vem da sessão; não se aceita `usuarioId` enviado pelo navegador (RS06).
- Tentativa de consultar certificado de outra pessoa, evento ainda aberto ou participante inelegível não pode revelar dados de certificado.

## Decisão de reimpressão e limites

- **Política de reimpressão:** a pessoa elegível pode abrir e imprimir novamente a página enquanto o evento permanecer em `EVENTO_ENCERRADO` e os critérios de elegibilidade forem atendidos. O serviço valida os critérios e gera os dados sob demanda a cada acesso, sem entidade de certificado, PDFs armazenados ou histórico de emissões (Q28).
- **Código/validação pública:** não faz parte do RF14 aprovado. Não adicionar código único, QR code ou endpoint público de validação nesta fase; a questão permanece aberta para trabalho futuro, caso o produto aprove esse requisito.
- **Formato:** o requisito pede uma página imprimível; o contrato usa HTML/Thymeleaf com CSS `@media print` e chamada de impressão do navegador. Não gerar PDF no servidor nem adicionar dependência sem requisito aprovado.

## Contrato F4-0

- `GET /participante/eventos/{eventoId}/certificado` exige `ROLE_PARTICIPANTE`. O único identificador de recurso recebido é `eventoId`. O controller usa `Principal.getName()` para identificar a pessoa pela sessão. Parâmetros de identidade enviados pelo cliente não participam da consulta.
- `CertificadoView` fornece `participanteNome` (`String`), `eventoTitulo` (`String`) e `cargaHorariaTotal` (`BigDecimal`). A tela e a impressão apresentam esses três dados. A view Thymeleaf é `participante/certificado`, com o DTO no atributo de modelo `certificado`.
- `CertificadoService` resolve o próprio participante, valida o estado atual do evento e exige ao menos uma inscrição `ATIVA` com `presente=true` do participante em atividade daquele evento. A soma usa apenas essas inscrições, preserva as frações e não tem mínimo adicional. O controller delega a regra ao serviço e traduz o resultado para a resposta HTTP.
- Exibir em “Minhas inscrições” uma única ação de certificado por `eventoId` elegível, mesmo com várias inscrições ou títulos iguais entre eventos. A consulta da lista usa a mesma regra de elegibilidade do serviço, aplicada à identidade da sessão. A ação aponta para a rota do certificado, que valida os critérios novamente no acesso direto.
- Reutilizar fragmentos visuais existentes; CSS de impressão oculta navegação, rodapé e controles, preservando o conteúdo do certificado.
- Para participante autenticado, evento inexistente, evento fora de `EVENTO_ENCERRADO` e ausência de presença válida retornam `404` com a mesma resposta genérica, sem dados de certificado ou indicação da causa. Visitante é redirecionado ao login. Usuário autenticado sem `ROLE_PARTICIPANTE` recebe `403`.

## Verificação do contrato

| Critério | Verificação em F4-1 e F4-2 |
|---|---|
| CA14.1 | Encerrado com presença válida permite acesso. Evento inexistente, aberto ou reaberto, inscrição cancelada, inscrição ativa sem presença e presença exclusiva de outro participante não dão acesso. Verificar login, perfil e que parâmetros de identidade do cliente não mudam o resultado. |
| CA14.2 | Exibir nome, título do evento e soma decimal apenas das inscrições válidas do próprio participante naquele evento. |
| CA14.3 | Exibir uma ação por evento elegível em “Minhas inscrições”. Em tela e na impressão, verificar os três dados do certificado e, na impressão, a ausência de navegação, rodapé e controles. Repetir o acesso enquanto elegível e verificar o bloqueio após reabertura. |

## Entregas

| Entrega | Escopo | Responsável | Dependência |
|---|---|---|---|
| **F4-0 — Contratos e decisão** | Registrar reimpressão, critérios, rota, view e fronteira serviço/controller. | Responsável pela Fase 4 | Nenhuma |
| **F4-1 — Regra e consulta do certificado** | Consulta consolidada, validação do evento encerrado/elegibilidade/identidade e endpoint protegido; testes unitários, integração, MVC e segurança. | Responsável pela Fase 4 | F4-0 |
| **F4-2 — Página imprimível e acesso** | Template do certificado, estilo de impressão e ação por evento em “Minhas inscrições”; teste E2E do fluxo elegível e casos sem acesso. | Responsável pela Fase 4 | Contrato F4-0; integração após F4-1 |
| **F4-3 — Integração e fechamento** | Regressão Maven, E2E, revisão cruzada, rastreabilidade, documentação da Fase 4 e preparação da revisão final do README/PR9. | Responsável pela Fase 4 | F4-1 e F4-2 |

## Definition of Done da Fase 4

- CA14.1–CA14.3 possuem testes correspondentes, incluindo inscrição cancelada e inscrição ativa sem presença.
- Não há vazamento de certificado por alteração de `eventoId` ou identidade de usuário no cliente.
- Soma usa apenas atividades com inscrição `ATIVA` e `presente=true`; frações de hora são preservadas.
- A página funciona em tela e em impressão, sem dependências não justificadas.
- `mvn -B verify`, E2E dos fluxos afetados e CI são executados; limitações são registradas.
- Requisitos, regras, questões e README pertinente são atualizados no mesmo trabalho. PR9 continua sendo o fechamento final e inclui os dados do grupo e o vídeo quando disponíveis.

## Fora do escopo

- Emissão ou validação pública de código/QR code.
- PDF gerado no servidor, assinatura digital, integração com autoridade externa ou histórico de emissões.
- Qualquer requisito funcional adicional sem aprovação do responsável pelo produto.
