# Regras de negócio — eventIF

**Status:** inicial; contém somente regras explicitamente presentes no escopo recebido.

## Regras confirmadas no escopo inicial
- **RN01:** toda conta criada pelo cadastro público recebe `ROLE_PARTICIPANTE`.
- **RN02:** um evento recém-criado inicia no estado `RASCUNHO`.
- **RN03:** a página inicial pública lista eventos no estado `PUBLICADO`.
- **RN04:** a página de certificado descrita em RF14 é disponibilizada para eventos no estado `ENCERRADO`.
- **RN05:** o certificado descrito em RF14 apresenta a carga horária das atividades em que o participante teve presença.

## Regras ainda não definidas
As regras sobre acumulação de perfis, vagas, duplicidade de inscrições, prazos, conflitos de horário, transições de estado, elegibilidade para certificado e validação pública estão em `open-questions.md`.

Não inferir regras adicionais a partir das recomendações ou exemplos. Registrar novas regras aqui somente após confirmação.
