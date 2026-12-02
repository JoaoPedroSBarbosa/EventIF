# eventIF

Sistema web para divulgação e gerenciamento de eventos acadêmicos, como semanas de curso, congressos e jornadas. A etapa inicial, desenvolvida na disciplina de Tópicos em Java para a Web, oferece uma página renderizada no servidor em `GET /`.

A plataforma tem como objetivo permitir a divulgação de eventos, inscrição em atividades, controle de presença e emissão de certificados.

## Públicos
- **Participantes:** alunos, servidores e comunidade externa.
- **Organizadores:** responsáveis pela gestão de eventos e atividades.
- **Administradores:** responsáveis pela administração da plataforma.

<<<<<<< HEAD
## Tecnologias obrigatórias
- Java 21
- Spring Boot 3.x
- Spring MVC + Thymeleaf (renderização no servidor; sem SPA/React)
- Spring Data JPA + Hibernate
- Spring Security 6 (autenticação por formulário e autorização por perfil)
- MySQL
- H2 exclusivamente para testes
- Maven
- Git
=======
## Tecnologias

Java 21, Maven 3.9.16 pelo Wrapper 3.3.4, Spring Boot 3.5.16, Spring MVC 6.2.19, Thymeleaf 3.1.5.RELEASE, Spring Data JPA 3.5.13, Hibernate ORM 6.6.53.Final, Spring Security 6.5.11 e Jakarta Validation 3.0.2 com Hibernate Validator 8.0.3.Final.

O desenvolvimento usa PostgreSQL 17.x com driver JDBC 42.7.11. Os testes usam H2 2.3.232, JUnit Jupiter 5.12.2, Mockito 5.17.0, Spring Boot Test 3.5.16 e Spring Security Test 6.5.11. O parent do Spring Boot gerencia as versões das bibliotecas.

A renderização é no servidor, com Spring MVC e Thymeleaf, sem SPA nem React. A escolha entre PostgreSQL e MySQL, e entre Maven e Gradle como decisão de produto, permanece registrada em `docs/architecture/decisions/`. A estrutura atual do repositório usa Maven e PostgreSQL.
>>>>>>> 37f8a91748265f8c86382e286df3f679defc4313

## Estado atual
**Fase:** levantamento e especificação de requisitos, com a estrutura inicial da aplicação já criada.

A página inicial responde em `GET /`. As funcionalidades de negócio estão registradas em `docs/requirements/functional-requirements.md`. Regras não definidas estão listadas em `docs/requirements/open-questions.md`.

## Documentação
- `AGENTS.md`: instruções para agentes de desenvolvimento.
- `SKILLS.md`: práticas e conhecimento recorrentes do projeto.
- `docs/requirements/`: requisitos e regras de negócio.
- `docs/architecture/decisions/`: decisões arquiteturais.
- `docs/testing/`: estratégia de testes.

## Status dos requisitos
Os requisitos funcionais RF01–RF14 foram recebidos como escopo inicial. Ainda precisam de detalhamento e critérios de aceitação antes de serem considerados especificados e aprovados para implementação.

<<<<<<< HEAD
## Desenvolvimento

### Pré-requisitos
- Java 21
- Maven
- MySQL (para o perfil `dev`)

### Banco de dados local (MySQL)
Criar o banco e o usuário usados pelo perfil `dev`:

```sql
CREATE DATABASE eventif CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'eventif'@'localhost' IDENTIFIED BY 'eventif';
GRANT ALL PRIVILEGES ON eventif.* TO 'eventif'@'localhost';
FLUSH PRIVILEGES;
=======
## Configuração local

1. Instale o JDK 21 e confira com `java -version`. Se usar `JAVA_HOME`, aponte para o JDK 21. O Wrapper baixa o Maven na primeira execução.
2. Inicie o PostgreSQL. Crie um banco `eventif` e um usuário local com acesso a ele, usando o pgAdmin ou o `psql`.
3. Defina as variáveis na sessão usada para iniciar a aplicação.

| Variável | Valor |
|---|---|
| `EVENTIF_DB_URL` | Opcional. Padrão `jdbc:postgresql://localhost:5432/eventif`. |
| `EVENTIF_DB_USER` | Usuário do PostgreSQL. |
| `EVENTIF_DB_PASSWORD` | Senha do usuário do PostgreSQL. |

A aplicação interrompe a inicialização se EVENTIF_DB_USER ou EVENTIF_DB_PASSWORD estiver ausente ou em branco e informa o nome de cada variável que precisa ser configurada.

No PowerShell, use o exemplo abaixo para informar as credenciais. Remova a variável de senha da sessão ao terminar.

```powershell
$eventifCredential = Get-Credential -Message 'Credenciais locais do PostgreSQL'
$env:EVENTIF_DB_USER = $eventifCredential.UserName
$env:EVENTIF_DB_PASSWORD = $eventifCredential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Em Linux ou macOS, exporte as mesmas variáveis de ambiente e execute `./mvnw spring-boot:run`. Abra `http://localhost:8080/`.

## Testes e compilação

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd compile
.\mvnw.cmd dependency:tree
```

Em Linux ou macOS, use `./mvnw` com os mesmos argumentos. O perfil `test` usa H2 em memória e executa sem uma instância do PostgreSQL.

## Configuração inicial

- `pom.xml` define as dependências e o plugin que permite executar a aplicação e empacotar um JAR.
- `application.properties` configura o PostgreSQL. `ddl-auto=none` impede alterações automáticas de esquema. `open-in-view=false` limita o contexto de persistência às operações da aplicação.
- `application-test.properties` seleciona H2 para os testes. Suas configurações ficam em `src/test/resources`.
- A segurança provisória permite a página inicial e os despachos de erro. A aplicação não cria o usuário padrão do Spring Boot.
- `AGENTS.md` documenta a responsabilidade de cada camada e as convenções para o desenvolvimento.
>>>>>>> 37f8a91748265f8c86382e286df3f679defc4313
