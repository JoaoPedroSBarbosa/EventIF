# Plano de execução — Fase 4: certificados e fechamento

**Status:** proposta de execução do RF14, registrada em 2026-12-03. O requisito e as regras base já estão aprovados; a política de reimpressão permanece **PENDENTE** em `docs/requirements/open-questions.md`.
**Dependências:** Fase 3 integrada e validada; modelo `Inscricao` e presença disponíveis.
**Divisão:** `phase-4-division.md`.

## Escopo

- **RF14:** disponibilizar ao participante elegível uma página de certificado imprimível para um evento `EVENTO_ENCERRADO`.
- Exibir nome do participante, identificação do evento e carga horária total das atividades com presença válida.
- Disponibilizar o acesso a partir de “Minhas inscrições”, somente para evento encerrado e quando o participante for elegível.
- Validar no serviço o estado do evento, a identidade da sessão e a elegibilidade, mesmo se a URL for acessada diretamente.
- Cobrir regras com testes unitários/integração, MVC/segurança e E2E; atualizar rastreabilidade e instruções.
- Fechar a política de reimpressão antes de considerar o RF14 pronto.

## Critérios de aceitação já aprovados

- **CA14.1:** certificado apenas para evento `EVENTO_ENCERRADO` e participante com presença em pelo menos uma atividade associada a inscrição `ATIVA` (RN07/RN17).
- **CA14.2:** apresenta nome do participante, identificação do evento e soma da carga horária das atividades cuja inscrição esteja `ATIVA` e `presente=true` (RN-L05/RN-L06).
- **CA14.3:** oferece página adequada para impressão.
- Identidade do participante vem da sessão; não se aceita `usuarioId` enviado pelo navegador (RS06).
- Tentativa de consultar certificado de outra pessoa, evento ainda aberto ou participante inelegível não pode revelar dados de certificado.

## Decisão pendente e limites

- **Política de reimpressão:** permanece **PENDENTE**. Recomenda-se permitir que a pessoa elegível abra e imprima novamente a página enquanto o evento permanecer encerrado e os critérios de elegibilidade forem atendidos. Como o RF14 pede uma página imprimível e não exige emissão única ou histórico, não se recomenda criar entidade persistida de certificado. Confirmar a recomendação em F4-0 antes de implementar.
- **Código/validação pública:** não faz parte do RF14 aprovado. Não adicionar código único, QR code ou endpoint público de validação nesta fase; a questão permanece aberta para trabalho futuro, caso o produto aprove esse requisito.
- **Formato:** o requisito pede uma página imprimível; a proposta é HTML/Thymeleaf com CSS `@media print` e chamada de impressão do navegador. Não gerar PDF no servidor nem adicionar dependência sem requisito aprovado.

## Contrato proposto para F4-0

- `GET /participante/eventos/{eventoId}/certificado` — usa `Principal` para identificar a pessoa; retorna a view imprimível somente após validar estado, vínculo de presença ativa e propriedade dos dados.
- `CertificadoView` (nome provisório): `participanteNome`, `eventoTitulo`, `cargaHorariaTotal` e, se necessário para a apresentação, `eventoLocal`/`eventoDataInicio`.
- `CertificadoService` concentra a elegibilidade e a consolidação; controller apenas obtém principal, chama o serviço e retorna a view.
- Exibir o link em “Minhas inscrições” como ação por evento, sem duplicá-lo por atividade. A consulta/serviço deve permitir que a tela determine a elegibilidade sem confiar em parâmetro do cliente.
- Reutilizar fragmentos visuais existentes; CSS de impressão oculta navegação, rodapé e controles, preservando o conteúdo do certificado.
- Resposta para ausência/ineligibilidade: seguir o padrão de recurso não encontrado já utilizado no projeto, sem confirmar a existência de evento privado ou certificado de terceiro.

## Entregas

| Entrega | Escopo | Responsável | Dependência |
|---|---|---|---|
| **F4-0 — Contratos e decisão** | Confirmar reimpressão recomendada, critérios, rota, view e fronteira serviço/controller. Manter código de validação fora do escopo. | A + B | Nenhuma |
| **F4-1 — Regra e consulta do certificado** | Consulta consolidada, validação do evento encerrado/elegibilidade/identidade e endpoint protegido; testes unitários, integração, MVC e segurança. | A | F4-0 |
| **F4-2 — Página imprimível e acesso** | Template do certificado, estilo de impressão e ação por evento em “Minhas inscrições”; teste E2E do fluxo elegível e casos sem acesso. | B | Contrato F4-0; integração após F4-1 |
| **F4-3 — Integração e fechamento** | Regressão Maven, E2E, revisão cruzada, rastreabilidade, documentação da Fase 4 e preparação da revisão final do README/PR9. | A + B | F4-1 e F4-2 |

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
