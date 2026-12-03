# Testes E2E do eventIF

Os testes usam Playwright com Chromium e percorrem a aplicação pela interface web. O pacote fica isolado do Maven para não adicionar dependências ao backend.

## Pré-requisitos

- Node.js 20 ou superior (20+).
- Docker Engine e Docker Compose v2.
- Arquivo `.env` configurado conforme o README da raiz, com `ADMIN_PASSWORD` e `DEMO_USERS_PASSWORD` preenchidas.
- Para usar o Chromium empacotado com Playwright, instale-o com `npm run install:browsers`. Se já tiver Chrome ou Edge instalado, não precisa baixar outro navegador.

## Preparar e executar

Na raiz do repositório, suba a aplicação e o MySQL:

```shell
docker compose up --build -d
```

Em outro terminal:

```shell
cd tests/e2e
npm ci
```

Para usar Google Chrome ou Microsoft Edge já instalado no Windows, escolha o canal e rode em modo visível:

```powershell
$env:PLAYWRIGHT_CHANNEL = "chrome" # ou "msedge"
$env:E2E_DEMO_PASSWORD = "senha configurada em DEMO_USERS_PASSWORD no .env"
npm run test:headed
```

Sem definir `PLAYWRIGHT_CHANNEL`, o Playwright usa o Chromium gerenciado por ele. Nesse caso, instale o navegador e execute os testes:

```shell
npm run install:browsers
npm test
```

Por padrão, os testes acessam `http://127.0.0.1:8080`. Para usar outra instância, defina `E2E_BASE_URL`, por exemplo `http://localhost:8081`.

Os cenários criam e-mails aleatórios para poderem rodar em paralelo e novamente sobre o mesmo banco. O relatório HTML local é salvo em `playwright-report/`; rastros e capturas de falhas ficam em `test-results/`.

## Executar o fluxo de certificados

Com a aplicação no perfil `dev` e o MySQL em execução, configure `E2E_DEMO_PASSWORD`
com o mesmo valor fictício de `DEMO_USERS_PASSWORD` usado pela aplicação. O teste também
aceita `DEMO_USERS_PASSWORD` no ambiente do Playwright. Se a conta de demonstração
usar outro e-mail, configure `E2E_ORGANIZADOR_EMAIL`. O participante é cadastrado
pela interface com um e-mail exclusivo.

Depois de instalar as dependências e preparar o navegador, execute em `tests/e2e`:

```shell
npm test -- tests/certificados.spec.js
npm test
```

O primeiro comando executa o fluxo de certificados. O segundo roda toda a suíte.
O teste exclui o evento criado, com suas atividades e inscrições, pela interface do
organizador. A conta exclusiva do participante pode permanecer no banco local.

## Cenários cobertos

- Cadastro de participante, login com a conta criada e navegação para a página inicial autenticada.
- Tentativa de cadastrar novamente o mesmo e-mail e exibição da mensagem de duplicidade.
- Login como organizador de demonstração, criação/publicação de evento, cadastro de atividade e exclusão do evento.
- Inscrição, cancelamento e reinscrição em atividade; chamada do organizador e conferência da presença em “Minhas inscrições”.
- Duas inscrições simultâneas disputando a última vaga, para validar capacidade e lock no MySQL/InnoDB.
- Certificado com ação única após o encerramento, soma decimal da carga horária, perda de acesso após reabertura e validação da apresentação em mídia de impressão.

Para encerrar o ambiente local, execute `docker compose down` na raiz. Use `docker compose down -v` somente se também quiser apagar o volume local do MySQL.
