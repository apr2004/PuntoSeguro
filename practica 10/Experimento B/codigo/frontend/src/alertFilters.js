export const ALL = 'TODOS';
export const PENDING = 'PENDIENTE_REVISION';
export const URGENCIES = ['RIESGO_INMINENTE', 'PREOCUPANTE', 'NORMAL'];

export function filterAlerts(alerts, state, urgency) {
  return alerts.filter(alert => (state === ALL || alert.estado === state) &&
    (urgency === ALL || alert.nivelUrgencia === urgency))
    .sort((a, b) => {
      if (state === PENDING) {
        const priority = Number(b.nivelUrgencia === 'RIESGO_INMINENTE') - Number(a.nivelUrgencia === 'RIESGO_INMINENTE');
        if (priority) return priority;
      }
      return new Date(b.fechaCreacion) - new Date(a.fechaCreacion);
    });
}
