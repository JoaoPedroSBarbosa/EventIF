# Requisitos não funcionais — eventIF

**Status:** levantamento inicial. Os itens abaixo são propostas de tópicos para especificação, não requisitos aprovados.

## Restrições tecnológicas obrigatórias
- Java 21 e Spring Boot 3.x.
- Spring MVC com Thymeleaf e renderização no servidor; não utilizar SPA/React.
- Spring Data JPA com Hibernate.
- Spring Security 6, autenticação por formulário e autorização por perfil.
- Banco relacional PostgreSQL ou MySQL; H2 somente nos testes.
- Maven ou Gradle, a definir.
- Repositório Git.

## Qualidades a especificar
Os valores, métricas e critérios de aceitação ainda precisam ser definidos.

- **Segurança:** proteção de credenciais, autorização no servidor, validação de entradas e proteção contra vulnerabilidades web comuns.
- **Privacidade:** tratamento de dados pessoais e definição de retenção e acesso.
- **Desempenho:** metas para carregamento de páginas, paginação e concorrência em inscrições.
- **Disponibilidade e recuperação:** expectativas de disponibilidade, backup e restauração.
- **Usabilidade e acessibilidade:** navegação por teclado, contraste, formulários acessíveis e responsividade.
- **Compatibilidade:** navegadores e dispositivos suportados.
- **Manutenibilidade:** organização em camadas, testes automatizados e documentação.
- **Observabilidade:** logs úteis sem exposição de dados sensíveis e diagnóstico de falhas.

## Próxima atividade
Transformar os tópicos relevantes em RNF identificados (RNF-001, RNF-002 etc.), com descrição mensurável, justificativa e critério de verificação, após discussão e aprovação.
