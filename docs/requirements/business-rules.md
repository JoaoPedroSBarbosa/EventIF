# Regras de negócio — eventIF

**Status:** consolidado em 2026-12-02 após respostas D4/D21.

**Convenções:**
- Regras canônicas usam prefixo `RN` (RN01–RN07).
- Regras legadas preservam seus identificadores como `RN-Lxx`. Não foram renumeradas.
- As regras ficam na **camada de serviço** e cada violação mostra uma **mensagem clara ao usuário**.
- Identificadores originais (RF, RNF, RS) permanecem estáveis.

## Regras canônicas (RN01–RN07)

- **RN01:** o e-mail do usuário é único.
- **RN02:** `Evento`: `dataFim ≥ dataInicio`. `Atividade`: `fim > início`, e `inicio`/`fim` dentro do período do evento.
- **RN03:** só se aceita inscrição em atividade de evento `PUBLICADO`.
- **RN04:** um participante não pode se inscrever duas vezes na mesma atividade.
- **RN05:** não há inscrição em atividade com vagas esgotadas.
- **RN06:** o cancelamento só é permitido antes do início da atividade.
- **RN07:** o certificado só existe para evento `ENCERRADO` e se o participante tiver presença em pelo menos uma atividade.

## Regras legadas preservadas (RN-L01–RN-L07)

- **RN-L01:** toda conta criada pelo cadastro público recebe `ROLE_PARTICIPANTE`.  
  *(RN01–RN07 não cobrem atribuição de perfil no cadastro; pré-condição para RF01.)*
- **RN-L02:** um evento recém-criado inicia no estado `RASCUNHO`.
- **RN-L03:** a página inicial pública lista eventos no estado `PUBLICADO`.
- **RN-L04:** ~~a página de certificado é disponibilizada para eventos no estado `ENCERRADO`.~~ **Substituída por RN07.** Mantida como histórico.
- **RN-L05:** o certificado apresenta a **carga horária** das atividades em que o participante teve presença.
- **RN-L06 (nova, resolve D21):** a carga horária total exibida no certificado é a **soma aritmética das `cargaHoraria`** das atividades em que o participante tem presença registrada (`presente = true`). Atividades sem presença não somam.
- **RN-L07 (nova, resolve D4):** a senha do usuário deve ter no mínimo **8 caracteres**, sem exigência de complexidade adicional (maiúsculas, símbolos, etc.). Aplicável no cadastro e na troca de senha.

## Regras ainda não definidas

- Vagas obrigatórias: ✅ resolvida por A1 (`Integer` positivo obrigatório).
- Transições de `Evento.status`, comportamento de categoria com eventos, cálculo de código de certificado, política de reimpressão, conflito de horário e efeito de `Usuario.ativo` permanecem em `open-questions.md`.

Não inferir regras adicionais a partir de recomendações ou exemplos. Registrar novas regras aqui somente após confirmação.