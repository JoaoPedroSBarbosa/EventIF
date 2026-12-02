# EventIF

- Consulte o documento de requisitos antes de implementar funcionalidades.
- Use Java 21, Spring Boot 3.x, Spring MVC e Thymeleaf para renderizar HTML no servidor.
- Preserve o gerenciamento de versões do parent. Mantenha PostgreSQL para desenvolvimento e H2 no escopo de testes.
- Use `config` para configuração geral, `security` para segurança e `controller` para entradas HTTP e seleção de views.
- Use `dto` para dados de entrada e saída, `entity` para persistência, `enums` para tipos enumerados e `exception` para exceções e seu tratamento.
- Coloque regras de negócio e limites transacionais em `service`. Preserve o acesso a dados em `repository`.
- Configure credenciais por variáveis de ambiente. Evite colocá-las em código, logs ou arquivos versionados.
- Execute os testes e a compilação com o Maven Wrapper após mudanças de código.
- Revise a configuração provisória de segurança quando implementar a autenticação e as regras de acesso previstas nos requisitos.
