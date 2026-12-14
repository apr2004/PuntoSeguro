import { test } from 'node:test';
import assert from 'node:assert/strict';
import { ALL, PENDING, filterAlerts } from '../src/alertFilters.js';

const alerts = [
  { id: 1, estado: PENDING, nivelUrgencia: 'NORMAL', fechaCreacion: '2026-01-05T00:00:00Z' },
  { id: 2, estado: PENDING, nivelUrgencia: 'RIESGO_INMINENTE', fechaCreacion: '2026-01-01T00:00:00Z' },
  { id: 3, estado: PENDING, nivelUrgencia: 'PREOCUPANTE', fechaCreacion: '2026-01-03T00:00:00Z' },
  { id: 4, estado: 'RESUELTA', nivelUrgencia: 'RIESGO_INMINENTE', fechaCreacion: '2026-01-04T00:00:00Z' },
  { id: 5, estado: PENDING, nivelUrgencia: 'RIESGO_INMINENTE', fechaCreacion: '2026-01-02T00:00:00Z' },
];
const ids = result => result.map(alert => alert.id);

test('combina estado y urgencia sin incluir otros estados', () => {
  assert.deepEqual(ids(filterAlerts(alerts, PENDING, 'RIESGO_INMINENTE')), [5, 2]);
  assert.deepEqual(ids(filterAlerts(alerts, 'RESUELTA', 'RIESGO_INMINENTE')), [4]);
});
test('sin resultados devuelve una lista vacia', () => {
  assert.deepEqual(filterAlerts(alerts, 'RESUELTA', 'NORMAL'), []);
});
test('por revisar prioriza riesgo y ordena por fecha en ambos grupos', () => {
  assert.deepEqual(ids(filterAlerts(alerts, PENDING, ALL)), [5, 2, 1, 3]);
});
test('opciones todos muestran todos los estados y urgencias por fecha', () => {
  assert.deepEqual(ids(filterAlerts(alerts, ALL, ALL)), [1, 4, 3, 5, 2]);
});
test('filtrar y ordenar no modifica los datos originales', () => {
  filterAlerts(alerts, ALL, ALL);
  assert.deepEqual(ids(alerts), [1, 2, 3, 4, 5]);
});
