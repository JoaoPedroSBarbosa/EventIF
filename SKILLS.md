# Guia de conhecimento e práticas — eventIF

Este documento reúne práticas recorrentes para trabalhar no eventIF. Ele complementa `AGENTS.md`, mas não substitui os requisitos e as decisões registradas em `docs/`.

## 1. Entendimento do domínio
- **Evento:** unidade acadêmica divulgada na plataforma, por exemplo congresso, jornada ou semana de curso.
- **Atividade:** item pertencente a um evento, no qual participantes podem se inscrever.
- **Participante:** pessoa que utiliza a plataforma para consultar eventos e participar de atividades.
- **Organizador:** usuário responsável por administrar eventos e atividades conforme as permissões que forem aprovadas.
- **Administrador:** usuário responsável por funções administrativas da plataforma.
- **Inscrição:** vínculo entre participante e atividade.
- **Presença:** registro de comparecimento de um participante em uma atividade.
- **Certificado:** documento associado à participação em um evento, conforme as regras que ainda serão detalhadas.

Essas definições são vocabulário inicial. Regras específicas de funcionamento permanecem sujeitas à especificação e aprovação.

## 2. Fluxo de trabalho para requisitos
1. Registrar a necessidade com identificador estável.
2. Identificar ator, pré-condições, fluxo principal, exceções e resultado esperado.
3. Definir critérios de aceitação verificáveis.
4. Registrar dúvidas e regras pendentes sem presumir respostas.
5. Relacionar requisitos a casos de uso, implementação e testes.
6. Atualizar a documentação quando uma decisão for confirmada.

## 3. Práticas de implementação
- Controllers recebem requisições, coordenam o fluxo e retornam views Thymeleaf.
- Serviços concentram casos de uso e regras de negócio.
- Repositórios encapsulam acesso a dados com Spring Data JPA.
- Entidades representam o modelo persistido; evite expor entidades diretamente em formulários ou respostas sem avaliar os riscos.
- Valide dados no servidor e apresente erros de forma compreensível.
- Use transações nos casos de uso que alteram dados relacionados.
- Faça autorização no servidor, além de ocultar ações na interface.
- Não escolha ainda modelagem de papéis, cardinalidades ou estados além do que estiver aprovado nos requisitos.

## 4. Estratégia de testes
- **Unitário:** testa regra ou unidade isolada, normalmente sem infraestrutura externa.
- **Integração:** testa colaboração entre componentes, persistência e configuração realista.
- **MVC/segurança:** testa rotas, validação, autenticação e autorização.
- **E2E:** percorre a aplicação por uma interface de navegador como um usuário.
- **Regressão:** garante que comportamentos previamente implementados continuem funcionando.

Cada requisito deve ter critérios de aceitação que possam ser convertidos em testes. Testes devem ser determinísticos, independentes e não depender de serviços externos instáveis.

## 5. Procedimento para cada evolução
1. Ler os documentos relevantes.
2. Confirmar o escopo e os critérios de aceitação da tarefa.
3. Implementar a menor mudança coerente.
4. Criar ou atualizar testes na mesma alteração.
5. Executar os testes adequados e registrar resultados.
6. Atualizar documentação e rastreabilidade.
7. Não marcar requisito como implementado enquanto os critérios e testes correspondentes não estiverem satisfeitos.

## 6. Decisões ainda abertas
Consultar `docs/requirements/open-questions.md` e `docs/architecture/decisions/README.md`. Este guia não resolve decisões pendentes por conta própria.
