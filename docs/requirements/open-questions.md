# Questões em aberto — eventIF

Este documento reúne dúvidas que afetam regras de negócio, modelagem ou critérios de aceitação. As alternativas abaixo são pontos para discussão, não decisões.

## Acesso e permissões
1. Uma conta pode acumular `ROLE_PARTICIPANTE` e `ROLE_ORGANIZADOR`?
2. Um administrador também pode atuar como participante ou organizador?
3. Um organizador pode gerenciar somente eventos próprios ou pode receber acesso a eventos de outros organizadores?
4. Como será criado o primeiro administrador da plataforma?

## Categorias e eventos
5. Um evento terá exatamente uma categoria ou poderá ter várias?
6. Quais campos são obrigatórios para um evento?
7. Quais transições de estado são permitidas? Um evento encerrado pode ser reaberto?
8. É permitido publicar um evento sem atividades?
9. O que acontece com eventos e atividades quando uma categoria é excluída?

## Atividades e inscrições
10. Cada atividade terá capacidade máxima de vagas? Haverá atividades sem limite?
11. Quais dados definem uma atividade (data, horários, local, carga horária etc.)?
12. Um participante pode se inscrever em várias atividades do mesmo evento?
13. A inscrição é imediata ou depende de aprovação?
14. O sistema deve bloquear inscrição quando não houver vagas?
15. Como evitar que duas inscrições concorrentes ocupem a mesma última vaga?
16. Haverá período de inscrição?
17. Até quando o participante poderá cancelar uma inscrição?
18. Uma inscrição cancelada poderá ser refeita?
19. O sistema deve impedir inscrições em atividades com conflito de horário?

## Presença
20. Em que momento o organizador pode marcar presença?
21. A presença poderá ser corrigida depois de registrada?
22. Como tratar inscrição cancelada e presença previamente marcada?
23. É necessário registrar quem marcou ou alterou a presença e quando?

## Certificados
24. Será emitido um certificado por evento, consolidando as atividades com presença?
25. A carga horária será a soma da carga horária das atividades com presença ou seguirá outra regra?
26. Haverá carga horária mínima para emissão?
27. O certificado terá código único ou página pública de validação?
28. Quem poderá acessar e reimprimir o certificado?

## Produto e operação
29. Quais informações públicas devem aparecer no perfil/detalhes de organizador?
30. A plataforma enviará e-mails (cadastro, inscrição, cancelamento ou certificado)?
31. Há requisitos de acessibilidade, responsividade e navegadores suportados?
32. Há requisitos de privacidade, retenção e exclusão de dados pessoais?

## Como encerrar uma questão
Quando uma resposta for confirmada pelo responsável pelo produto:
1. Atualizar o documento de requisitos ou regras de negócio correspondente.
2. Registrar a decisão em `docs/architecture/decisions/` quando ela tiver impacto arquitetural; decisões puramente de negócio devem ficar documentadas nas regras de negócio.
3. Remover ou marcar a questão como resolvida neste documento.
4. Definir critérios de aceitação e testes relacionados.
