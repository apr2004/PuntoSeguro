import React, { useEffect, useState } from 'react';
import { api } from './api';

const grade = new Intl.NumberFormat('es-ES', { maximumFractionDigits: 2 });

function factorText({ tipo, valor }) {
  switch (tipo) {
    case 'FALTAS_INJUSTIFICADAS':
      return `${valor} días con faltas sin justificar`;
    case 'MEDIA_BAJA':
      return `Nota media de ${grade.format(valor)} sobre 10`;
    case 'OBSERVACIONES_MARCADAS':
      return valor === 1 ? '1 observación marcada por un docente' : `${valor} observaciones marcadas por docentes`;
    default:
      return 'Otro indicio de seguimiento';
  }
}

export default function DropoutAlerts({ token, onOpenStudent }) {
  const [alerts, setAlerts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setError('');
    api(token, '/dropout-alerts', { signal: controller.signal })
      .then(items => { if (!controller.signal.aborted) setAlerts(items); })
      .catch(error => { if (!controller.signal.aborted) setError(error.message); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [token, refresh]);

  return <section className="panel" aria-labelledby="dropout-title">
    <div className="section-title">
      <div>
        <h2 id="dropout-title">Riesgo de abandono escolar</h2>
        <p>Indicios para que el equipo docente revise la situación de cada estudiante.</p>
      </div>
      <button type="button" className="secondary" disabled={loading} onClick={() => setRefresh(value => value + 1)}>
        Actualizar
      </button>
    </div>
    {error && <p className="message error" role="alert">{error}</p>}
    {loading && <p role="status">Calculando alertas…</p>}
    {!loading && !error && alerts.length === 0 && <p className="empty">No hay alertas de abandono para tu alumnado.</p>}
    <div className="record-list">
      {alerts.map(item => <article className="record" key={item.alumnoId}>
        <div>
          <strong>{item.nombre} {item.apellidos}</strong>
          <p>Últimos {item.diasAnalizados} días</p>
          <ul>{item.factores.map(factor => <li key={factor.tipo}>{factorText(factor)}</li>)}</ul>
          <button type="button" className="link-button" onClick={() => onOpenStudent(item.alumnoId)}>
            Abrir ficha del estudiante
          </button>
        </div>
      </article>)}
    </div>
  </section>;
}
