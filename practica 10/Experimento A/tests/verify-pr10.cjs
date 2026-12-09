const assert = require('node:assert/strict');
const { chromium } = require('playwright');
const url = 'http://127.0.0.1:3000';
const pending = 'PENDIENTE_REVISION';

function alert(id, estado, nivelUrgencia, resumen) {
  return { id, reportId: id, estado, nivelUrgencia, resumen, fechaCreacion: `2026-11-${20 + id}T12:00:00` };
}

async function main() {
  const browser = await chromium.launch({ channel: 'chrome', headless: true });
  try {
    const page = await browser.newPage({ viewport: { width: 1024, height: 768 } });
    page.setDefaultTimeout(10000);
    const errors = [];
    page.on('pageerror', error => errors.push(error.message));

    const login = await page.request.post(url + '/api/auth/login', {
      data: { email: 'centro@puntoseguro.local', password: 'puntoseguro' }
    });
    assert.equal(login.status(), 200);
    const session = await login.json();
    const realAlerts = await page.request.get(url + '/api/alerts', {
      headers: { Authorization: `Bearer ${session.accessToken}` }
    });
    assert.equal(realAlerts.status(), 200);
    const actual = await realAlerts.json();
    assert.ok(Array.isArray(actual));
    console.log('Alertas en la base local: ' + actual.length);
    await page.addInitScript(token => sessionStorage.setItem('puntoseguro_token', token), session.accessToken);

    let alerts = [
      alert(6, pending, 'NORMAL', 'Normal reciente'),
      alert(5, 'REVISADA', 'RIESGO_INMINENTE', 'Inminente revisada'),
      alert(4, pending, 'RIESGO_INMINENTE', 'Inminente reciente'),
      alert(3, pending, 'PREOCUPANTE', 'Preocupante'),
      alert(2, pending, 'RIESGO_INMINENTE', 'Inminente anterior'),
      alert(1, pending, 'NORMAL', 'Normal anterior')
    ];
    await page.route('**/api/alerts', route => route.fulfill({ json: alerts }));
    await page.route('**/api/reports/4', route => route.fulfill({
      json: { conversacion: [{ rol: 'ALUMNO', texto: 'Relato ficticio de prueba' }] }
    }));
    await page.goto(url);
    await page.getByRole('button', { name: 'Alertas', exact: true }).click();
    const status = page.getByRole('combobox', { name: 'Estado' });
    const urgency = page.getByRole('combobox', { name: 'Urgencia' });
    const cards = page.locator('.alert-card > p');
    const texts = () => cards.allTextContents();
    await cards.first().waitFor();
    assert.equal(await status.inputValue(), pending);
    assert.deepEqual(await texts(), ['Inminente reciente', 'Inminente anterior', 'Normal reciente', 'Preocupante', 'Normal anterior']);

    await urgency.selectOption('RIESGO_INMINENTE');
    assert.deepEqual(await texts(), ['Inminente reciente', 'Inminente anterior']);
    await status.selectOption('REVISADA');
    assert.deepEqual(await texts(), ['Inminente revisada']);
    await urgency.selectOption('NORMAL');
    await page.getByRole('status').filter({ hasText: 'No hay alertas que coincidan con los filtros.' }).waitFor();

    await status.selectOption('');
    await urgency.selectOption('');
    assert.deepEqual(await texts(), ['Normal reciente', 'Inminente revisada', 'Inminente reciente', 'Preocupante', 'Inminente anterior', 'Normal anterior']);
    await status.selectOption(pending);
    await page.locator('.alert-card').filter({ hasText: 'Inminente reciente' }).getByRole('button', { name: 'Ver conversación' }).click();
    await page.getByText('Relato ficticio de prueba').waitFor();

    await page.setViewportSize({ width: 360, height: 780 });
    assert.ok(await status.isVisible());
    assert.ok(await urgency.isVisible());
    assert.ok(await page.evaluate(() => document.querySelector('.alert-filters').scrollWidth <= document.querySelector('.alert-filters').clientWidth));
    await urgency.selectOption('NORMAL');
    alerts = [alert(7, pending, 'NORMAL', 'Normal nueva'), ...alerts];
    const refresh = page.waitForResponse(response => response.url().endsWith('/api/alerts'));
    await page.getByRole('button', { name: 'Actualizar' }).click();
    await refresh;
    await page.getByText('Normal nueva').waitFor();
    assert.equal(await urgency.inputValue(), 'NORMAL');
    assert.deepEqual(await texts(), ['Normal nueva', 'Normal reciente', 'Normal anterior']);
    assert.deepEqual(errors, []);
    console.log('OK: autenticación y endpoint reales; prioridad, filtros combinados, vacío, conversación, actualización y filtros en móvil con alertas ficticias.');
  } finally {
    await browser.close();
  }
}

main().catch(error => { console.error(error); process.exitCode = 1; });

