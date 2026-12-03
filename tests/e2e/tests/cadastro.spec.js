const { test, expect } = require('@playwright/test');
const { randomUUID } = require('node:crypto');

function novoEmail() {
  return `e2e-${randomUUID()}@eventif.local`;
}

async function preencherCadastro(page, email) {
  await page.getByLabel('Nome Completo').fill('Participante E2E');
  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Senha').fill('senha-e2e-123');
}

test('visitante cria conta, entra e chega à página inicial', async ({ page }) => {
  const email = novoEmail();

  await page.goto('/cadastro', { waitUntil: 'domcontentloaded' });
  await preencherCadastro(page, email);
  await page.getByRole('button', { name: 'Cadastrar' }).click();

  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByText('Conta criada com sucesso.')).toBeVisible();

  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Senha').fill('senha-e2e-123');
  await page.getByRole('button', { name: 'Entrar' }).click();

  await expect(page).toHaveURL('/');
  await expect(page.getByRole('heading', { name: 'Bem-vindo ao eventIF' })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Minhas Inscrições' })).toBeVisible();
});

test('cadastro duplicado apresenta mensagem de erro', async ({ page }) => {
  const email = novoEmail();

  await page.goto('/cadastro', { waitUntil: 'domcontentloaded' });
  await preencherCadastro(page, email);
  await page.getByRole('button', { name: 'Cadastrar' }).click();
  await expect(page).toHaveURL(/\/login$/);

  await page.goto('/cadastro', { waitUntil: 'domcontentloaded' });
  await preencherCadastro(page, email);
  await page.getByRole('button', { name: 'Cadastrar' }).click();

  await expect(page).toHaveURL(/\/cadastro$/);
  await expect(page.getByText('E-mail já cadastrado')).toBeVisible();
});
