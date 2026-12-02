# Instruções para agentes — eventIF

## 1. Contexto do projeto
eventIF é um sistema web para divulgação e gerenciamento de eventos acadêmicos, como semanas de curso, congressos e jornadas. A plataforma atende participantes (alunos, servidores e comunidade externa), organizadores e administradores.

O sistema deverá permitir divulgação de eventos, inscrições em atividades, controle de presença e emissão de certificados.

Consulte o documento de requisitos antes de implementar funcionalidades.

## 2. Tecnologias obrigatórias
- Java 21
- Spring Boot 3.x
- Spring MVC e Thymeleaf, com renderização no servidor
- Não utilizar SPA nem React
- Spring Data JPA com Hibernate
- Spring Security 6, autenticação por formulário e autorização por perfil
- Banco relacional MySQL
- H2 somente em testes
<<<<<<< HEAD
- Maven
=======
- Maven ou Gradle (a definir como decisão de produto)
>>>>>>> 37f8a91748265f8c86382e286df3f679defc4313
- Git

Não substitua essas tecnologias sem autorização explícita.

A estrutura já versionada usa o Maven Wrapper e o parent do Spring Boot para gerenciar versões. O desenvolvimento local atual usa PostgreSQL; os testes usam H2. Essas escolhas da estrutura inicial não encerram as decisões ainda abertas em `docs/architecture/decisions/`.

## 3. Fonte de verdade e decisões
- Consulte `README.md`, `SKILLS.md` e `docs/` antes de implementar.
- Requisitos funcionais estão em `docs/requirements/functional-requirements.md`.
- Regras ainda não decididas devem permanecer identificadas como **PENDENTE**.
- Não transforme sugestões, convenções técnicas ou hipóteses em regras aprovadas.
- Ao receber uma decisão do responsável pelo produto, atualize o documento pertinente e o registro de decisões.
- Preserve os identificadores RF/RNF existentes. Não renumere requisitos sem autorização.
- Se uma solicitação conflitar com requisito ou tecnologia obrigatória, sinalize o conflito antes de implementar.

## 4. Diretrizes de desenvolvimento
- Priorize código simples, coeso, legível e testável.
- Separe responsabilidades por camadas e mantenha regras de negócio fora dos controllers e templates.
- Use `config` para configuração geral, `security` para segurança e `controller` para entradas HTTP e seleção de views.
- Use `dto` para dados de entrada e saída, `entity` para persistência, `enums` para tipos enumerados e `exception` para exceções e seu tratamento.
- Coloque regras de negócio e limites transacionais em `service`. Preserve o acesso a dados em `repository`.
- Use validação no servidor para entradas recebidas.
- Proteja operações e recursos de acordo com as permissões efetivamente definidas.
- Não confie apenas na interface para aplicar autorização ou regras de negócio.
- Evite duplicidade de inscrições e condições de corrida na reserva de vagas; defina e teste a estratégia quando a regra de negócio for aprovada.
- Configure credenciais por variáveis de ambiente. Evite colocá-las em código, logs ou arquivos versionados.
- Não exponha senhas, tokens ou dados sensíveis em logs.
- Não adicione dependências sem justificar sua necessidade.
- Não introduza funcionalidades que não estejam nos requisitos aprovados ou em uma tarefa explicitamente autorizada.
- Revise a configuração provisória de segurança quando implementar a autenticação e as regras de acesso previstas nos requisitos.

## 5. Testes e qualidade contínua
Toda evolução deve preservar e ampliar a suíte de testes. Antes de considerar uma tarefa concluída:
1. Compile o projeto.
2. Execute testes unitários.
3. Execute testes de integração.
4. Execute testes de MVC e segurança pertinentes.
5. Execute testes E2E dos fluxos afetados, quando a infraestrutura E2E estiver disponível.
6. Verifique regressões e atualize a documentação.

Execute a compilação e os testes com o Maven Wrapper após mudanças de código. A estratégia detalhada está em `docs/testing/test-strategy.md`.

Não declare testes como aprovados sem executá-los. Informe claramente testes não executados e limitações do ambiente.

## 6. Documentação
- Mantenha este arquivo focado em instruções para agentes.
- Mantenha `SKILLS.md` como guia de conhecimento e procedimentos recorrentes do projeto.
- Mantenha requisitos, regras de negócio, arquitetura, decisões e estratégia de testes nos documentos próprios em `docs/`.
- Atualize a documentação na mesma alteração que modificar comportamento, requisitos ou decisões relevantes.

## 7. Idioma e comunicação
A documentação do produto deve ser escrita em português brasileiro, preservando nomes técnicos, identificadores e termos de código quando apropriado.