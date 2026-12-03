# ADR-012 — Concorrência na reserva de vagas

- **Status:** aceita.
- **Data:** 2026-12-03.
- **Decisão:** responsável pelo produto, com recomendação técnica registrada.

## Contexto

RN05 exige que inscrições ativas nunca ultrapassem `Atividade.vagas`. Uma contagem simples seguida de `INSERT` permite que duas transações concorrentes leiam a última vaga como disponível e ambas concluam a inscrição. A constraint única `(usuario_id, atividade_id)` evita duplicidade da mesma pessoa, mas não protege a capacidade total.

## Decisão

No caso de uso transacional de inscrição ou reinscrição, adquirir lock pessimista de escrita na linha da `Atividade` antes de verificar a inscrição existente e contar as inscrições `ATIVA`. Gravar ou reativar a inscrição dentro da mesma transação somente quando a contagem for menor que a capacidade.

Manter a constraint única `(usuario_id, atividade_id)` como proteção de integridade. Toda rota/caso de uso que reserve uma vaga deve seguir o mesmo protocolo de lock.

## Alternativas consideradas

- **Somente constraint única por usuário/atividade:** rejeitada como estratégia de capacidade, pois permite inscrições de pessoas diferentes excederem a última vaga.
- **Lock otimista em `Atividade`:** não adotado; precisaria de versão e tratamento de retries/conflitos para todas as transações que alterem a capacidade ou as inscrições.
- **Contagem sem lock:** rejeitada por permitir corrida entre leitura de vagas e gravação.

## Consequências

- Transações de inscrição na mesma atividade são serializadas; atividades diferentes podem continuar em paralelo.
- O lock deve ser obtido dentro de uma transação e antes da contagem. Reduzir capacidade também valida que `vagas >= inscrições ATIVA`; alterações concorrentes de capacidade devem preservar esse limite.
- A implementação precisa de teste concorrente contra MySQL/InnoDB; testes H2 isolados não demonstram o comportamento do lock de produção.
- A constraint única continua necessária para manter uma linha por participante/atividade.
