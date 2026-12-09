import React, { useEffect, useState } from 'react';
import { api } from './api';

const urgencyLabels = { NORMAL: 'Normal', PREOCUPANTE: 'Preocupante', RIESGO_INMINENTE: 'Riesgo inminente' };
const pendingStatus = 'PENDIENTE_REVISION';
const imminentRisk = 'RIESGO_INMINENTE';

function reviewLabel(status) {
  if (status === pendingStatus) return 'Pendiente de revisión';
  const label = status.toLocaleLowerCase('es-ES').replaceAll('_', ' ');
  return label.charAt(0).toLocaleUpperCase('es-ES') + label.slice(1);
}

function Alerts({ token }) {
  const [alerts, setAlerts] = useState([]);
  const [reports, setReports] = useState({});
  const [open, setOpen] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [status, setStatus] = useState(pendingStatus);
  const [urgency, setUrgency] = useState('');

  const statuses = new Set([pendingStatus, ...alerts.map(alert => alert.estado)]);
  const selectedStatus = statuses.has(status) ? status : '';
  const pendingView = selectedStatus === pendingStatus;
  const visibleAlerts = alerts.filter(alert =>
    (!selectedStatus || alert.estado === selectedStatus) && (!urgency || alert.nivelUrgencia === urgency)
  );

  if (pendingView) {
    visibleAlerts.sort((first, second) =>
      Number(second.nivelUrgencia === imminentRisk) - Number(first.nivelUrgencia === imminentRisk)
    );
  }

  async function load() {
    setError('');
    setLoading(true);
    try {
      const nextAlerts = await api(token, '/alerts');
      setAlerts(nextAlerts);
      setStatus(current =>
        current === pendingStatus || nextAlerts.some(alert => alert.estado === current) ? current : ''
      );
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, [token]);

  async function toggle(alert) {
    if (open === alert.id) {
      setOpen(null);
      return;
    }
    setOpen(alert.id);
    if (reports[alert.reportId]) return;
    try {
      const report = await api(token, `/reports/${alert.reportId}`);
      setReports(current => ({ ...current, [alert.reportId]: report }));
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="alerts-page">
      <div className="page-heading">
        <span className="eyebrow">EQUIPO DEL CENTRO</span>
        <h1>Alertas de Reportes</h1>
        <p>Revisa las comunicaciones del alumnado. Ninguna alerta confirma por sí sola un Caso confirmado.</p>
      </div>
      <section className="panel">
        <div className="section-title">
          <div>
            <h2>{pendingView ? 'Por revisar' : 'Bandeja de alertas'}</h2>
            <p>{pendingView ? 'Primero el riesgo inminente. Dentro de cada grupo, las más recientes primero.' : 'Las más recientes aparecen primero.'}</p>
          </div>
          <button className="secondary" onClick={load} disabled={loading}>Actualizar</button>
        </div>
        <div className="alert-filters">
          <label>
            Estado
            <select value={selectedStatus} onChange={event => setStatus(event.target.value)}>
              <option value="">Todos los estados</option>
              {[...statuses].map(value => <option key={value} value={value}>{reviewLabel(value)}</option>)}
            </select>
          </label>
          <label>
            Urgencia
            <select value={urgency} onChange={event => setUrgency(event.target.value)}>
              <option value="">Todas las urgencias</option>
              {Object.entries(urgencyLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
            </select>
          </label>
        </div>
        {error && <p className="message error" role="alert">{error}</p>}
        {loading ? (
          <p role="status">Cargando alertas…</p>
        ) : visibleAlerts.length === 0 ? (
          <p className="empty" role="status">
            {alerts.length === 0 ? 'Todavía no hay alertas.' : 'No hay alertas que coincidan con los filtros.'}
          </p>
        ) : (
          <div className="alert-list">
            {visibleAlerts.map(alert => (
              <article className={`alert-card urgency-${alert.nivelUrgencia.toLowerCase()}`} key={alert.id}>
                <div className="alert-head">
                  <div>
                    <strong>{urgencyLabels[alert.nivelUrgencia]}</strong>
                    <span>{reviewLabel(alert.estado)}</span>
                  </div>
                  <small>{new Date(alert.fechaCreacion).toLocaleString('es-ES')}</small>
                </div>
                <p>{alert.resumen}</p>
                <button className="link-button" onClick={() => toggle(alert)}>
                  {open === alert.id ? 'Ocultar conversación' : 'Ver conversación'}
                </button>
                {open === alert.id && reports[alert.reportId] && (
                  <div className="alert-detail">
                    {reports[alert.reportId].conversacion.map((message, index) => (
                      <p key={index}><strong>{message.rol === 'ALUMNO' ? 'Alumno' : 'Asistente'}:</strong> {message.texto}</p>
                    ))}
                  </div>
                )}
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}

export default Alerts;
