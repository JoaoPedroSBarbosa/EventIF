# Regras de negócio — eventIF

**Status:** atualizado em 2026-12-03 após respostas do responsável pelo produto para D8, D10, Q8, Q16, Q18, Q19, Q20 e Q33.

**Convenções:**
- Regras canônicas usam prefixo `RN` (RN01–RN14).
- Regras legadas preservam seus identificadores como `RN-Lxx`. Não foram renumeradas.
- As regras ficam na **camada de serviço** e cada violação mostra uma **mensagem clara ao usuário**.
- Identificadores originais (RF, RNF, RS) permanecem estáveis.

## Regras canônicas (RN01–RN14)

- **RN01:** o e-mail do usuário é único.
- **RN02:** `Evento`: `dataFim ≥ dataInicio`. `Atividade`: `fim > início`, e `inicio`/`fim` dentro do período do evento.
- **RN03:** só se aceita inscrição em atividade de evento `PUBLICADO` e dentro do período configurado para inscrições (RN09).
- **RN04:** um participante não pode se inscrever duas vezes na mesma atividade.
- **RN05:** não há inscrição em atividade com vagas esgotadas.
- **RN06:** o cancelamento só é permitido antes do início da atividade.
- **RN07:** o certificado só existe para evento `EVENTO_ENCERRADO` e se o participante tiver presença em pelo menos uma atividade.
- **RN08:** excluir uma categoria não exclui os eventos associados; eles permanecem sem categoria.
- **RN09:** o período de inscrição deve ser configurável. A granularidade e os limites do período permanecem **PENDENTES**.
- **RN10:** um participante pode fazer nova inscrição na mesma atividade após cancelar a inscrição anterior. O modelo para distinguir inscrição ativa e cancelada permanece **PENDENTE**.
- **RN11:** o sistema não bloqueia inscrições em atividades com conflito de horário.
- **RN12:** o organizador pode marcar presença em qualquer momento enquanto o evento estiver em `EVENTO_INICIADO`.
- **RN13:** é permitido publicar um evento sem atividades.
- **RN14:** é permitido criar evento sem categoria; um evento pode ter zero ou uma categoria.

## Ciclo de vida do evento — decisão aprovada em 2026-12-03

O ciclo principal de `Evento.status` é `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`. O organizador responsável pelo evento executa cada transição.

“Inscrições iniciadas” e “Inscrições encerradas” descrevem o período de inscrição configurável (RN09), separado de `Evento.status`. A granularidade e os limites desse período permanecem **PENDENTES**. Reabertura, despublicação e retorno a estados anteriores permanecem **PENDENTES**.

## Regras legadas preservadas (RN-L01–RN-L07)

- **RN-L01:** toda conta criada pelo cadastro público recebe `ROLE_PARTICIPANTE`.  
  *(RN01–RN07 não cobrem atribuição de perfil no cadastro; pré-condição para RF01.)*
- **RN-L02:** um evento recém-criado inicia no estado `RASCUNHO`; os estados subsequentes confirmados em D10 estão registrados acima.
- **RN-L03:** a página inicial pública lista somente eventos no estado `PUBLICADO`. Eventos em `EVENTO_INICIADO` ou `EVENTO_ENCERRADO` não aparecem na página inicial (Q34).
- **RN-L04:** ~~a página de certificado é disponibilizada para eventos no estado `ENCERRADO`.~~ **Substituída por RN07.** Mantida como histórico.
- **RN-L05:** o certificado apresenta a **carga horária** das atividades em que o participante teve presença.
- **RN-L06 (nova, resolve D21):** a carga horária total exibida no certificado é a **soma aritmética das `cargaHoraria`** das atividades em que o participante tem presença registrada (`presente = true`). Atividades sem presença não somam.
- **RN-L07 (nova, resolve D4):** a senha do usuário deve ter no mínimo **8 caracteres**, sem exigência de complexidade adicional (maiúsculas, símbolos, etc.). Aplicável no cadastro e na troca de senha.

## Regras ainda não definidas

- Vagas obrigatórias: ✅ resolvida por A1 (`Integer` positivo obrigatório).
- Escopo e limites do período de inscrição; persistência de cancelamento e reinscrição; reabertura/despublicação e visibilidade de eventos em outros estados; cálculo de código de certificado; política de reimpressão; efeito de `Usuario.ativo` permanecem em `open-questions.md`.

Não inferir regras adicionais a partir de recomendações ou exemplos. Registrar novas regras aqui somente após confirmação.
