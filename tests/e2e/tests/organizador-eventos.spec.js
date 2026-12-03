const { test, expect } = require('@playwright/test');
const { randomUUID } = require('node:crypto');

function dataHoraLocal(data) {
  const doisDigitos = valor => String(valor).padStart(2, '0');
  return `${data.getFullYear()}-${doisDigitos(data.getMonth() + 1)}-${doisDigitos(data.getDate())}`
    + `T${doisDigitos(data.getHours())}:${doisDigitos(data.getMinutes())}`;
}

test('organizador cria, publica e exclui evento com atividade', async ({ page }) => {
  const senha = process.env.E2E_DEMO_PASSWORD || process.env.DEMO_USERS_PASSWORD;
  test.skip(!senha, 'Defina E2E_DEMO_PASSWORD com o valor de DEMO_USERS_PASSWORD do ambiente local.');

  const email = process.env.E2E_ORGANIZADOR_EMAIL || 'organizador@eventif.local';
  const tituloEvento = `Evento E2E ${randomUUID()}`;
  const tituloAtividade = `Atividade E2E ${randomUUID()}`;
  const inicioEvento = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);
  inicioEvento.setHours(9, 0, 0, 0);
  const fimEvento = new Date(inicioEvento);
  fimEvento.setHours(17, 0, 0, 0);
  const inicioAtividade = new Date(inicioEvento);
  inicioAtividade.setHours(10, 0, 0, 0);
  const fimAtividade = new Date(inicioEvento);
  fimAtividade.setHours(11, 0, 0, 0);
  const fimInscricao = new Date(inicioEvento);
  fimInscricao.setDate(fimInscricao.getDate() - 1);
  fimInscricao.setHours(18, 0, 0, 0);

  await page.goto('/login');
  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Senha').fill(senha);
  await page.getByRole('button', { name: 'Entrar' }).click();
  await expect(page).toHaveURL('/');

  await page.getByRole('link', { name: 'Meus Eventos' }).click();
  await page.getByRole('link', { name: 'Novo Evento' }).click();
  await page.getByLabel('Título').fill(tituloEvento);
  await page.getByLabel('Descrição').fill('Evento criado pelo teste E2E.');
  await page.getByLabel('Local').fill('Auditório E2E');
  await page.getByLabel('Início').fill(dataHoraLocal(inicioEvento));
  await page.getByLabel('Encerramento').fill(dataHoraLocal(fimEvento));
  await page.getByRole('button', { name: 'Salvar rascunho' }).click();
  await expect(page.getByText('Evento criado como rascunho.')).toBeVisible();

  const cartaoEvento = page.locator('article').filter({ hasText: tituloEvento });
  await expect(cartaoEvento).toBeVisible();
  await cartaoEvento.getByRole('button', { name: 'Publicar' }).click();
  await expect(cartaoEvento.getByText('PUBLICADO')).toBeVisible();
  await cartaoEvento.getByRole('link', { name: 'Atividades' }).click();
  await page.getByRole('link', { name: 'Nova atividade' }).click();
  await page.getByLabel('Título').fill(tituloAtividade);
  await page.getByLabel('Tipo').fill('Oficina E2E');
  await page.getByLabel('Início da atividade').fill(dataHoraLocal(inicioAtividade));
  await page.getByLabel('Fim da atividade').fill(dataHoraLocal(fimAtividade));
  await page.getByLabel('Início das inscrições').fill(dataHoraLocal(new Date()));
  await page.getByLabel('Fim das inscrições').fill(dataHoraLocal(fimInscricao));
  await page.getByLabel('Carga horária (horas)').fill('1.50');
  await page.getByLabel('Vagas').fill('20');
  await page.getByRole('button', { name: 'Salvar atividade' }).click();
  await expect(page.getByText(tituloAtividade)).toBeVisible();

  await page.getByRole('link', { name: 'Meus eventos' }).click();
  const eventoParaExcluir = page.locator('article').filter({ hasText: tituloEvento });
  page.once('dialog', dialog => dialog.accept());
  await eventoParaExcluir.getByRole('button', { name: 'Excluir' }).click();
  await expect(page.getByText(tituloEvento)).toHaveCount(0);
});
