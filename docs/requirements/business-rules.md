# Regras de negócio — eventIF

**Status:** atualizado em 2026-12-03 após decisões do responsável pelo produto para D8, D10, Q8, Q15, Q16, Q17, Q18, Q19, Q20, Q22, Q33 e regras complementares da Fase 3.

**Convenções:**
- Regras canônicas usam prefixo `RN` (RN01–RN20).
- Regras legadas preservam seus identificadores como `RN-Lxx`. Não foram renumeradas.
- As regras ficam na **camada de serviço** e cada violação mostra uma **mensagem clara ao usuário**.
- Identificadores originais (RF, RNF, RS) permanecem estáveis.

## Regras canônicas (RN01–RN20)

- **RN01:** o e-mail do usuário é único.
- **RN02:** `Evento`: `dataFim ≥ dataInicio`. `Atividade`: `fim > início`, e `inicio`/`fim` dentro do período do evento.
- **RN03:** só se aceita inscrição em atividade de evento `PUBLICADO` e dentro do período configurado para aquela atividade (RN09).
- **RN04:** um participante não pode se inscrever duas vezes na mesma atividade.
- **RN05:** não há inscrição em atividade com vagas esgotadas.
- **RN06:** o participante pode cancelar a inscrição a qualquer momento antes de o evento atingir `EVENTO_ENCERRADO`.
- **RN07:** o certificado só existe para evento `EVENTO_ENCERRADO` e se o participante tiver presença em pelo menos uma atividade com inscrição `ATIVA`.
- **RN08:** excluir uma categoria não exclui os eventos associados; eles permanecem sem categoria.
- **RN09:** cada atividade tem seu próprio período de inscrição, definido pelo organizador responsável pelo evento. O período é inclusivo nos dois limites: aceita-se inscrição quando `agora >= inicioInscricao` e `agora <= fimInscricao`.
- **RN10:** um participante pode fazer nova inscrição na mesma atividade após cancelar a anterior, seguindo as mesmas regras e validações da inscrição original. Mantém-se uma única linha `Inscricao` por participante e atividade, com estado `ATIVA` ou `CANCELADA`; a reinscrição reativa a mesma linha, atualiza `dataHora` e redefine `presente` como `false`. O histórico de ciclos anteriores não é mantido.
- **RN11:** o sistema não bloqueia inscrições em atividades com conflito de horário.
- **RN12:** o organizador pode marcar presença em qualquer momento enquanto o evento estiver em `EVENTO_INICIADO`.
- **RN13:** é permitido publicar um evento sem atividades.
- **RN14:** é permitido criar evento sem categoria; um evento pode ter zero ou uma categoria.
- **RN15:** o organizador responsável pode despublicar um evento em qualquer estado; após a ação, o estado passa a `RASCUNHO`.
- **RN16:** um evento só pode ser reaberto se estiver em `EVENTO_ENCERRADO`; após a ação, o estado passa a `PUBLICADO`.
- **RN17:** inscrição cancelada não aparece na lista de presença da atividade. Se havia presença registrada, ela deixa de contar para certificado; a reinscrição reativa a inscrição sem presença.
- **RN18:** excluir um evento também exclui todas as atividades e inscrições associadas, ativas ou canceladas. Excluir uma atividade também exclui suas inscrições. A exclusão dessas linhas não mantém histórico de participação.
- **RN19:** o organizador não pode reduzir `Atividade.vagas` para um valor menor que a quantidade de inscrições `ATIVA` naquela atividade. A regra é validada na camada de serviço.
- **RN20:** inscrição e reinscrição serializam a reserva por atividade: em uma transação, bloquear a linha da atividade, contar inscrições `ATIVA` e gravar somente se houver vaga. A restrição única por participante/atividade também é obrigatória.

## Ciclo de vida do evento — decisão aprovada em 2026-12-03

O ciclo principal de `Evento.status` é `RASCUNHO` → `PUBLICADO` → `EVENTO_INICIADO` → `EVENTO_ENCERRADO`. O organizador responsável pelo evento executa cada transição.

“Inscrições iniciadas” e “Inscrições encerradas” descrevem o período de inscrição definido pelo organizador responsável para cada atividade (RN09), separado de `Evento.status`. Ambos os instantes-limite são válidos para inscrição. O organizador responsável pode despublicar o evento de qualquer estado para `RASCUNHO` (RN15) e reabrir um evento `EVENTO_ENCERRADO` para `PUBLICADO` (RN16).

## Regras legadas preservadas (RN-L01–RN-L07)

- **RN-L01:** toda conta criada pelo cadastro público recebe `ROLE_PARTICIPANTE`.  
  *(RN01–RN07 não cobrem atribuição de perfil no cadastro; pré-condição para RF01.)*
- **RN-L02:** um evento recém-criado inicia no estado `RASCUNHO`; os estados subsequentes confirmados em D10 estão registrados acima.
- **RN-L03:** a página inicial pública lista somente eventos no estado `PUBLICADO`. Eventos em `EVENTO_INICIADO` ou `EVENTO_ENCERRADO` não aparecem na página inicial (Q34).
- **RN-L04:** ~~a página de certificado é disponibilizada para eventos no estado `ENCERRADO`.~~ **Substituída por RN07.** Mantida como histórico.
- **RN-L05:** o certificado apresenta a **carga horária** das atividades em que o participante teve presença.
- **RN-L06 (nova, resolve D21):** a carga horária total exibida no certificado é a **soma aritmética das `cargaHoraria`** das atividades em que o participante tem presença registrada (`presente = true`) e inscrição `ATIVA`. Atividades sem presença ou com inscrição cancelada não somam.
- **RN-L07 (nova, resolve D4):** a senha do usuário deve ter no mínimo **8 caracteres**, sem exigência de complexidade adicional (maiúsculas, símbolos, etc.). Aplicável no cadastro e na troca de senha.

## Reimpressão de certificado — decisão F4-0

- O participante pode abrir e imprimir novamente o certificado enquanto o evento permanecer em `EVENTO_ENCERRADO` e a elegibilidade do RN07 continuar atendida. Os dados são calculados sob demanda a cada acesso. Não há entidade de certificado, armazenamento de PDFs ou histórico de emissões (Q28).

## Regras ainda não definidas

- Vagas obrigatórias: ✅ resolvida por A1 (`Integer` positivo obrigatório).
- Cálculo de código de certificado e efeito de `Usuario.ativo` permanecem em `open-questions.md`.

Não inferir regras adicionais a partir de recomendações ou exemplos. Registrar novas regras aqui somente após confirmação.
