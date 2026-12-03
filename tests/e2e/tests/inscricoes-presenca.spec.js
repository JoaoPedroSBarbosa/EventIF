const { test, expect } = require('@playwright/test');
const { randomUUID } = require('node:crypto');

function dataHoraLocal(data) {
  const doisDigitos = valor => String(valor).padStart(2, '0');
  return `${data.getFullYear()}-${doisDigitos(data.getMonth() + 1)}-${doisDigitos(data.getDate())}`
    + `T${doisDigitos(data.getHours())}:${doisDigitos(data.getMinutes())}`;
}

async function entrar(page, email, senha) {
  await page.goto('/login');
  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Senha').fill(senha);
  await page.getByRole('button', { name: 'Entrar' }).click();
  await expect(page).toHaveURL('/');
}

test('participante se inscreve, cancela, reinscreve e tem presença registrada', async ({ page }) => {
  const senha = process.env.E2E_DEMO_PASSWORD || process.env.DEMO_USERS_PASSWORD;
  test.skip(!senha, 'Defina E2E_DEMO_PASSWORD com o valor de DEMO_USERS_PASSWORD do ambiente local.');

  const organizadorEmail = process.env.E2E_ORGANIZADOR_EMAIL || 'organizador@eventif.local';
  const participanteEmail = process.env.E2E_PARTICIPANTE_EMAIL || 'participante@eventif.local';
  const sufixo = randomUUID();
  const tituloEvento = `Inscrições E2E ${sufixo}`;
  const tituloAtividade = `Atividade de inscrição E2E ${sufixo}`;
  const inicioEvento = new Date(Date.now() + 10 * 24 * 60 * 60 * 1000);
  inicioEvento.setHours(9, 0, 0, 0);
  const fimEvento = new Date(inicioEvento);
  fimEvento.setHours(17, 0, 0, 0);
  const inicioAtividade = new Date(inicioEvento);
  inicioAtividade.setHours(10, 0, 0, 0);
  const fimAtividade = new Date(inicioEvento);
  fimAtividade.setHours(12, 0, 0, 0);
  const inicioInscricao = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000);
  const fimInscricao = new Date(Date.now() + 5 * 24 * 60 * 60 * 1000);

  await entrar(page, organizadorEmail, senha);
  await page.getByRole('link', { name: 'Meus Eventos' }).click();
  await page.getByRole('link', { name: 'Novo Evento' }).click();
  await page.getByLabel('Título').fill(tituloEvento);
  await page.getByLabel('Descrição').fill('Evento criado pelo fluxo E2E de inscrições.');
  await page.getByLabel('Local').fill('Auditório E2E');
  await page.getByLabel('Início').fill(dataHoraLocal(inicioEvento));
  await page.getByLabel('Encerramento').fill(dataHoraLocal(fimEvento));
  await page.getByRole('button', { name: 'Salvar rascunho' }).click();

  const cartaoEvento = page.locator('article').filter({ hasText: tituloEvento });
  await cartaoEvento.getByRole('button', { name: 'Publicar' }).click();
  await cartaoEvento.getByRole('link', { name: 'Atividades' }).click();
  const idEvento = page.url().match(/\/organizador\/eventos\/(\d+)\/atividades/)[1];
  await page.getByRole('link', { name: 'Nova atividade' }).click();
  await page.getByLabel('Título').fill(tituloAtividade);
  await page.getByLabel('Tipo').fill('Oficina E2E');
  await page.getByLabel('Início da atividade').fill(dataHoraLocal(inicioAtividade));
  await page.getByLabel('Fim da atividade').fill(dataHoraLocal(fimAtividade));
  await page.getByLabel('Início das inscrições').fill(dataHoraLocal(inicioInscricao));
  await page.getByLabel('Fim das inscrições').fill(dataHoraLocal(fimInscricao));
  await page.getByLabel('Carga horária (horas)').fill('2.00');
  await page.getByLabel('Vagas').fill('5');
  await page.getByRole('button', { name: 'Salvar atividade' }).click();

  const urlEvento = `/eventos/${idEvento}`;
  await page.goto(urlEvento);
  await page.getByRole('button', { name: 'Sair' }).click();
  await entrar(page, participanteEmail, senha);
  await page.goto(urlEvento);
  await page.getByRole('button', { name: 'Inscrever-se' }).click();
  await expect(page.getByText('Inscrição realizada com sucesso.')).toBeVisible();

  await page.getByRole('button', { name: 'Sair' }).click();
  await entrar(page, participanteEmail, senha);
  await page.getByRole('link', { name: 'Minhas Inscrições' }).click();
  const linhaInscricao = page.locator('tr').filter({ hasText: tituloAtividade });
  await expect(linhaInscricao).toBeVisible();
  await linhaInscricao.getByRole('button', { name: 'Cancelar inscrição' }).click();
  await expect(page.getByText('Inscrição cancelada com sucesso.')).toBeVisible();
  await expect(linhaInscricao.getByText('Cancelada', { exact: true })).toBeVisible();

  await page.goto(urlEvento);
  await page.getByRole('button', { name: 'Inscrever-se' }).click();
  await expect(page.getByText('Inscrição realizada com sucesso.')).toBeVisible();

  await page.getByRole('button', { name: 'Sair' }).click();
  await entrar(page, organizadorEmail, senha);
  await page.getByRole('link', { name: 'Meus Eventos' }).click();
  const cartaoOrganizador = page.locator('article').filter({ hasText: tituloEvento });
  await cartaoOrganizador.getByRole('button', { name: 'Iniciar evento' }).click();
  await expect(cartaoOrganizador.getByText('EVENTO_INICIADO')).toBeVisible();
  await cartaoOrganizador.getByRole('link', { name: 'Atividades' }).click();
  const linhaAtividade = page.locator('tr').filter({ hasText: tituloAtividade });
  await linhaAtividade.getByRole('link', { name: 'Presença' }).click();
  await page.getByLabel('Presença de Participante de Teste').check();
  await page.getByRole('button', { name: 'Salvar Presenças' }).click();
  await expect(page.getByText('Presenças atualizadas com sucesso.')).toBeVisible();

  await page.getByRole('button', { name: 'Sair' }).click();
  await entrar(page, participanteEmail, senha);
  await page.getByRole('link', { name: 'Minhas Inscrições' }).click();
  await expect(page.locator('tr').filter({ hasText: tituloAtividade }).getByText('Presente')).toBeVisible();
});

test('duas inscrições simultâneas não excedem a última vaga', async ({ page, browser }) => {
  const senha = process.env.E2E_DEMO_PASSWORD || process.env.DEMO_USERS_PASSWORD;
  test.skip(!senha, 'Defina E2E_DEMO_PASSWORD com o valor de DEMO_USERS_PASSWORD do ambiente local.');

  const organizadorEmail = process.env.E2E_ORGANIZADOR_EMAIL || 'organizador@eventif.local';
  const sufixo = randomUUID();
  const tituloEvento = `Última vaga E2E ${sufixo}`;
  const tituloAtividade = `Atividade concorrente E2E ${sufixo}`;
  const emailUm = `concorrente-1-${sufixo}@eventif.local`;
  const emailDois = `concorrente-2-${sufixo}@eventif.local`;
  const senhaParticipante = 'senha-e2e-123';
  const inicioEvento = new Date(Date.now() + 10 * 24 * 60 * 60 * 1000);
  inicioEvento.setHours(9, 0, 0, 0);
  const fimEvento = new Date(inicioEvento);
  fimEvento.setHours(17, 0, 0, 0);
  const inicioAtividade = new Date(inicioEvento);
  inicioAtividade.setHours(10, 0, 0, 0);
  const fimAtividade = new Date(inicioEvento);
  fimAtividade.setHours(12, 0, 0, 0);
  const inicioInscricao = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000);
  const fimInscricao = new Date(Date.now() + 5 * 24 * 60 * 60 * 1000);

  await entrar(page, organizadorEmail, senha);
  await page.getByRole('link', { name: 'Meus Eventos' }).click();
  await page.getByRole('link', { name: 'Novo Evento' }).click();
  await page.getByLabel('Título').fill(tituloEvento);
  await page.getByLabel('Descrição').fill('Teste de concorrência na última vaga.');
  await page.getByLabel('Local').fill('Auditório E2E');
  await page.getByLabel('Início').fill(dataHoraLocal(inicioEvento));
  await page.getByLabel('Encerramento').fill(dataHoraLocal(fimEvento));
  await page.getByRole('button', { name: 'Salvar rascunho' }).click();
  const cartaoEvento = page.locator('article').filter({ hasText: tituloEvento });
  await cartaoEvento.getByRole('button', { name: 'Publicar' }).click();
  await cartaoEvento.getByRole('link', { name: 'Atividades' }).click();
  const idEvento = page.url().match(/\/organizador\/eventos\/(\d+)\/atividades/)[1];
  await page.getByRole('link', { name: 'Nova atividade' }).click();
  await page.getByLabel('Título').fill(tituloAtividade);
  await page.getByLabel('Tipo').fill('Oficina E2E');
  await page.getByLabel('Início da atividade').fill(dataHoraLocal(inicioAtividade));
  await page.getByLabel('Fim da atividade').fill(dataHoraLocal(fimAtividade));
  await page.getByLabel('Início das inscrições').fill(dataHoraLocal(inicioInscricao));
  await page.getByLabel('Fim das inscrições').fill(dataHoraLocal(fimInscricao));
  await page.getByLabel('Carga horária (horas)').fill('1.00');
  await page.getByLabel('Vagas').fill('1');
  await page.getByRole('button', { name: 'Salvar atividade' }).click();
  const urlEvento = `/eventos/${idEvento}`;
  await page.goto(urlEvento);

  const contextoUm = await browser.newContext();
  const contextoDois = await browser.newContext();
  const participanteUm = await contextoUm.newPage();
  const participanteDois = await contextoDois.newPage();
  for (const [pagina, email] of [[participanteUm, emailUm], [participanteDois, emailDois]]) {
    await pagina.goto('/cadastro');
    await pagina.getByLabel('Nome Completo').fill(email);
    await pagina.getByLabel('E-mail').fill(email);
    await pagina.getByLabel('Senha').fill(senhaParticipante);
    await pagina.getByRole('button', { name: 'Cadastrar' }).click();
    await expect(pagina).toHaveURL(/\/login$/);
    await pagina.getByLabel('E-mail').fill(email);
    await pagina.getByLabel('Senha').fill(senhaParticipante);
    await pagina.getByRole('button', { name: 'Entrar' }).click();
    await expect(pagina).toHaveURL('/');
  }

  await Promise.all([participanteUm.goto(urlEvento), participanteDois.goto(urlEvento)]);
  await Promise.all([
    participanteUm.getByRole('button', { name: 'Inscrever-se' }).click(),
    participanteDois.getByRole('button', { name: 'Inscrever-se' }).click()
  ]);
  await expect(participanteUm).toHaveURL(urlEvento);
  await expect(participanteDois).toHaveURL(urlEvento);
  const sucessos = await Promise.all([
    participanteUm.getByText('Inscrição realizada com sucesso.').count(),
    participanteDois.getByText('Inscrição realizada com sucesso.').count()
  ]);
  const cheias = await Promise.all([
    participanteUm.getByText('Não há vagas disponíveis nesta atividade.').count(),
    participanteDois.getByText('Não há vagas disponíveis nesta atividade.').count()
  ]);
  expect(sucessos.reduce((total, count) => total + count, 0)).toBe(1);
  expect(cheias.reduce((total, count) => total + count, 0)).toBe(1);

  await Promise.all([
    participanteUm.goto('/participante/minhas-inscricoes'),
    participanteDois.goto('/participante/minhas-inscricoes')
  ]);
  const inscricoesAtivas = await Promise.all([
    participanteUm.locator('tr').filter({ hasText: tituloAtividade }).count(),
    participanteDois.locator('tr').filter({ hasText: tituloAtividade }).count()
  ]);
  expect(inscricoesAtivas.reduce((total, count) => total + count, 0)).toBe(1);
  await contextoUm.close();
  await contextoDois.close();
});
