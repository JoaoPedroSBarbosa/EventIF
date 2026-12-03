const { test, expect } = require('@playwright/test');
const { randomUUID } = require('node:crypto');

function dataHoraLocal(data) {
  const doisDigitos = valor => String(valor).padStart(2, '0');
  return [data.getFullYear(), doisDigitos(data.getMonth() + 1), doisDigitos(data.getDate())].join('-')
    + 'T' + [doisDigitos(data.getHours()), doisDigitos(data.getMinutes())].join(':');
}

async function entrar(page, email, senha) {
  await page.goto('/login');
  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Senha').fill(senha);
  await page.getByRole('button', { name: 'Entrar' }).click();
  await expect(page).toHaveURL('/');
}

async function criarAtividade(page, atividade, inicioEvento, inicioInscricao, fimInscricao) {
  const inicio = new Date(inicioEvento);
  inicio.setHours(atividade.hora);
  const fim = new Date(inicio);
  fim.setMinutes(fim.getMinutes() + atividade.minutos);

  await page.getByRole('link', { name: 'Nova atividade' }).click();
  await page.getByLabel('Título').fill(atividade.titulo);
  await page.getByLabel('Tipo').fill('Oficina E2E');
  await page.getByLabel('Início da atividade').fill(dataHoraLocal(inicio));
  await page.getByLabel('Fim da atividade').fill(dataHoraLocal(fim));
  await page.getByLabel('Início das inscrições').fill(dataHoraLocal(inicioInscricao));
  await page.getByLabel('Fim das inscrições').fill(dataHoraLocal(fimInscricao));
  await page.getByLabel('Carga horária (horas)').fill(atividade.cargaHoraria);
  await page.getByLabel('Vagas').fill('5');
  await page.getByRole('button', { name: 'Salvar atividade' }).click();
  await expect(page.getByRole('row').filter({ hasText: atividade.titulo })).toBeVisible();
}

async function conferirDados(dadosCertificado) {
  for (const dado of dadosCertificado) {
    await expect(dado).toBeVisible();
  }
}

async function conferirImpressao(page, dadosCertificado) {
  expect(await page.evaluate(() => window.matchMedia('screen').matches)).toBe(true);

  const alerta = page.locator('.certificado-pagina > div.container');
  await expect(alerta).toBeAttached();
  // O fragmento de alertas existe mesmo sem uma mensagem enviada pelo servidor.
  if (!(await alerta.innerText()).trim()) {
    await alerta.evaluate(elemento => { elemento.textContent = 'Alerta para o teste de impressão'; });
  }

  const botao = page.getByRole('button', { name: 'Imprimir Certificado', includeHidden: true });
  const elementosExternos = [
    page.locator('header'),
    page.getByRole('navigation', { includeHidden: true }),
    alerta,
    page.locator('footer'),
    page.locator('.certificado-principal > div.d-print-none'),
    botao
  ];
  for (const elemento of elementosExternos) {
    await expect(elemento).toBeVisible();
  }

  await page.emulateMedia({ media: 'print' });
  expect(await page.evaluate(() => window.matchMedia('print').matches)).toBe(true);
  for (const elemento of elementosExternos) {
    await expect(elemento).toBeHidden();
  }
  await conferirDados(dadosCertificado);

  await page.emulateMedia({ media: 'screen' });
  expect(await page.evaluate(() => window.matchMedia('screen').matches)).toBe(true);
  await expect(botao).toBeVisible();
  await page.evaluate(() => {
    window.chamadasDeImpressao = 0;
    window.print = () => { window.chamadasDeImpressao += 1; };
  });
  await botao.click();
  expect(await page.evaluate(() => window.chamadasDeImpressao)).toBe(1);
}

test('certificado fica disponível após encerramento, pode ser impresso e perde o acesso ao reabrir', async ({ page, browser }) => {
  const senhaOrganizador = process.env.E2E_DEMO_PASSWORD || process.env.DEMO_USERS_PASSWORD;
  test.skip(!senhaOrganizador, 'Defina E2E_DEMO_PASSWORD com o valor de DEMO_USERS_PASSWORD do ambiente local.');
  test.setTimeout(120_000);

  const organizadorEmail = process.env.E2E_ORGANIZADOR_EMAIL || 'organizador@eventif.local';
  const sufixo = randomUUID();
  const tituloEvento = 'Certificado E2E ' + sufixo;
  const nomeParticipante = 'Participante Certificado ' + sufixo.slice(0, 8);
  const participanteEmail = 'certificado-' + sufixo + '@eventif.local';
  const senhaParticipante = 'senha-e2e-123';
  const atividades = [
    { titulo: 'Oficina 1 ' + sufixo, hora: 10, minutos: 75, cargaHoraria: '1.25' },
    { titulo: 'Oficina 2 ' + sufixo, hora: 13, minutos: 150, cargaHoraria: '2.50' }
  ];
  const inicioEvento = new Date();
  inicioEvento.setDate(inicioEvento.getDate() + 10);
  inicioEvento.setHours(9, 0, 0, 0);
  const fimEvento = new Date(inicioEvento);
  fimEvento.setHours(17);
  // A janela de vários dias deixa folga para diferenças de fuso.
  const inicioInscricao = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000);
  const fimInscricao = new Date(Date.now() + 5 * 24 * 60 * 60 * 1000);

  const contextoParticipante = await browser.newContext();
  const cartaoEvento = page.locator('article').filter({
    has: page.getByRole('heading', { name: tituloEvento, exact: true })
  });
  let tentouCriarEvento = false;
  try {
    const participante = await contextoParticipante.newPage();
    const { idEvento, urlAtividades } = await test.step('Preparar evento e duas atividades pela interface', async () => {
      await entrar(page, organizadorEmail, senhaOrganizador);
      await page.getByRole('link', { name: 'Meus Eventos' }).click();
      await page.getByRole('link', { name: 'Novo Evento' }).click();
      await page.getByLabel('Título').fill(tituloEvento);
      await page.getByLabel('Descrição').fill('Evento criado para testar certificados.');
      await page.getByLabel('Local').fill('Auditório E2E');
      await page.getByLabel('Início').fill(dataHoraLocal(inicioEvento));
      await page.getByLabel('Encerramento').fill(dataHoraLocal(fimEvento));
      tentouCriarEvento = true;
      await page.getByRole('button', { name: 'Salvar rascunho' }).click();
      await cartaoEvento.getByRole('button', { name: 'Publicar', exact: true }).click();
      await expect(cartaoEvento.getByText('PUBLICADO', { exact: true })).toBeVisible();
      await cartaoEvento.getByRole('link', { name: 'Atividades' }).click();
      await expect(page).toHaveURL(/\/organizador\/eventos\/\d+\/atividades$/);
      const urlAtividades = page.url();
      const [, idEvento] = urlAtividades.match(/\/organizador\/eventos\/(\d+)\/atividades$/);
      for (const atividade of atividades) {
        await criarAtividade(page, atividade, inicioEvento, inicioInscricao, fimInscricao);
      }
      return { idEvento, urlAtividades };
    });

    const caminhoCertificado = '/participante/eventos/' + idEvento + '/certificado';
    const linkCertificado = participante.locator('a[href="' + caminhoCertificado + '"]');
    await test.step('A — Disponibilidade somente após encerramento, com um link por evento', async () => {
      await participante.goto('/cadastro');
      await participante.getByLabel('Nome Completo').fill(nomeParticipante);
      await participante.getByLabel('E-mail').fill(participanteEmail);
      await participante.getByLabel('Senha').fill(senhaParticipante);
      await participante.getByRole('button', { name: 'Cadastrar' }).click();
      await expect(participante).toHaveURL(/\/login$/);
      await entrar(participante, participanteEmail, senhaParticipante);

      await participante.goto('/eventos/' + idEvento);
      for (const atividade of atividades) {
        const cartaoAtividade = participante.locator('article').filter({
          has: participante.getByRole('heading', { name: atividade.titulo, exact: true })
        });
        await cartaoAtividade.getByRole('button', { name: 'Inscrever-se', exact: true }).click();
        await expect(participante.getByText('Inscrição realizada com sucesso.')).toBeVisible();
      }

      await page.getByRole('link', { name: 'Meus Eventos', exact: true }).click();
      await cartaoEvento.getByRole('button', { name: 'Iniciar evento', exact: true }).click();
      await expect(cartaoEvento.getByText('EVENTO_INICIADO', { exact: true })).toBeVisible();
      for (const atividade of atividades) {
        await page.goto(urlAtividades);
        const linha = page.getByRole('row').filter({ hasText: atividade.titulo });
        await linha.getByRole('link', { name: 'Presença', exact: true }).click();
        await page.getByLabel('Presença de ' + nomeParticipante, { exact: true }).check();
        await page.getByRole('button', { name: 'Salvar Presenças' }).click();
        await expect(page.getByText('Presenças atualizadas com sucesso.')).toBeVisible();
      }

      await participante.getByRole('link', { name: 'Minhas Inscrições' }).click();
      for (const atividade of atividades) {
        const linha = participante.getByRole('row').filter({ hasText: atividade.titulo });
        await expect(linha.getByText('Presente', { exact: true })).toBeVisible();
      }
      await expect(linkCertificado).toHaveCount(0);

      await page.getByRole('link', { name: 'Meus Eventos' }).click();
      await cartaoEvento.getByRole('button', { name: 'Encerrar evento', exact: true }).click();
      await expect(cartaoEvento.getByText('EVENTO_ENCERRADO', { exact: true })).toBeVisible();
      await participante.reload();
      await expect(linkCertificado).toHaveCount(1);
      await expect(linkCertificado).toHaveText(tituloEvento + ' — Ver certificado');
    });

    const conteudo = participante.locator('.certificado-conteudo');
    const dadosCertificado = [
      conteudo.getByRole('heading', { name: nomeParticipante, exact: true }),
      conteudo.getByText(tituloEvento, { exact: true }),
      conteudo.getByText('3,75', { exact: true })
    ];

    await test.step('B — Conteúdo real do certificado e total de 3,75 horas', async () => {
      await linkCertificado.click();
      await expect(participante).toHaveURL(caminhoCertificado);
      await conferirDados(dadosCertificado);
      await expect(conteudo).toContainText(/3,75\s+horas/);
    });

    await test.step('D — Layout de impressão e chamada a window.print', async () => {
      await conferirImpressao(participante, dadosCertificado);
    });

    await test.step('C — Perda da elegibilidade após reabertura', async () => {
      await cartaoEvento.getByRole('button', { name: 'Reabrir evento', exact: true }).click();
      await expect(cartaoEvento.getByText('PUBLICADO', { exact: true })).toBeVisible();
      await participante.getByRole('link', { name: 'Minhas Inscrições' }).click();
      await expect(linkCertificado).toHaveCount(0);
      const resposta = await participante.goto(caminhoCertificado);
      expect(resposta.status()).toBe(404);
      await expect(participante).toHaveURL(caminhoCertificado);
      await expect(conteudo).toHaveCount(0);
    });
  } finally {
    try {
      if (tentouCriarEvento) {
        await page.goto('/organizador/eventos');
        if (await cartaoEvento.count()) {
          page.once('dialog', dialog => dialog.accept());
          await cartaoEvento.getByRole('button', { name: 'Excluir', exact: true }).click();
          await expect(cartaoEvento).toHaveCount(0);
        }
      }
    } finally {
      await contextoParticipante.close();
    }
  }
});
