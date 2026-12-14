import React, { useEffect, useRef, useState } from 'react';
import { api } from './api';

const caseTypes = { FISICO: 'Físico', VERBAL: 'Verbal', SOCIAL: 'Social', CIBERACOSO: 'Ciberacoso', OTRO: 'Otro' };
const recurrences = { SI: 'Sí', NO: 'No', DESCONOCIDO: 'Desconocida' };
const measureTypes = {
  ENTREVISTA: 'Entrevista', SEGUIMIENTO: 'Seguimiento', SUPERVISION: 'Supervisión',
  APOYO_ORIENTACION: 'Apoyo de orientación', CONTACTO_FAMILIA: 'Contacto con la familia', OTRA: 'Otra',
};
const statuses = { PENDIENTE: 'Pendiente', EN_SEGUIMIENTO: 'En seguimiento', FINALIZADA: 'Finalizada' };
const outcomes = { DESCONOCIDO: 'Desconocido', FAVORABLE: 'Favorable', SIN_MEJORA: 'Sin mejora' };
const resultLabels = { DESCONOCIDO: 'Resultado aún desconocido', FAVORABLE: 'Resultado favorable', SIN_MEJORA: 'Sin mejora registrada' };
const factorLabels = { TIPO_ACOSO: 'Tipo de acoso', REITERACION: 'Reiteración' };
const initialCase = { tipo: '', reiteracion: 'DESCONOCIDO', fundamento: '', reutilizable: false };
const initialMeasure = { tipo: '', descripcion: '', estado: 'PENDIENTE', resultado: 'DESCONOCIDO' };
const dateFormat = new Intl.DateTimeFormat('es-ES', { dateStyle: 'medium', timeStyle: 'short' });
const formatDate = value => dateFormat.format(new Date(value));
const body = (method, value) => ({ method, body: JSON.stringify(value) });

function Select({ label, options, value, onChange, disabled = false }) {
  return <label>{label}
    <select required disabled={disabled} value={value} onChange={event => onChange(event.target.value)}>
      {!value && <option value="">Elige una opción</option>}
      {Object.entries(options).map(([key, text]) => <option key={key} value={key}>{text}</option>)}
    </select>
  </label>;
}

function ErrorMessage({ message }) {
  const ref = useRef(null);
  useEffect(() => { if (message) ref.current?.focus(); }, [message]);
  return message ? <p ref={ref} tabIndex={-1} role="alert" className="message error">{message}</p> : null;
}

function MeasureHistory({ token, path }) {
  const [versions, setVersions] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => {
    const controller = new AbortController();
    api(token, path, { signal: controller.signal })
      .then(items => { if (!controller.signal.aborted) setVersions(items); })
      .catch(error => { if (!controller.signal.aborted) setError(error.message); });
    return () => controller.abort();
  }, [token, path]);

  if (error) return <ErrorMessage message={error} />;
  if (!versions) return <p role="status">Cargando historial…</p>;
  return <ol className="observation-history" aria-label="Historial de la medida">
    {versions.map(version => <li key={version.version}>
      <strong>{version.editor.nombre} · <time dateTime={version.fechaEdicion}>{formatDate(version.fechaEdicion)}</time></strong>
      <p>{measureTypes[version.tipo]} · {statuses[version.estado]} · {resultLabels[version.resultado]}</p>
      <p className="observation-text">{version.descripcion}</p>
      {version.fechaAplicacion && <small>Aplicada por {version.aplicadoPor.nombre} el {formatDate(version.fechaAplicacion)}</small>}
    </li>)}
  </ol>;
}

function MeasureCard({ token, path, measure, busy, onEdit }) {
  const [showHistory, setShowHistory] = useState(false);
  return <article className="record observation">
    <div>
      <strong>{measureTypes[measure.tipo]} · {statuses[measure.estado]}</strong>
      <p className="observation-text">{measure.descripcion}</p>
      <p>{resultLabels[measure.resultado]}</p>
      <small>Creada por {measure.autor.nombre} · <time dateTime={measure.fechaCreacion}>{formatDate(measure.fechaCreacion)}</time></small>
      {measure.fechaAplicacion && <p><small>Aplicada por {measure.aplicadoPor.nombre} el {formatDate(measure.fechaAplicacion)}</small></p>}
      {showHistory && <MeasureHistory key={measure.version} token={token} path={`${path}/${measure.id}/history`} />}
    </div>
    <div className="record-actions">
      <button type="button" aria-expanded={showHistory} onClick={() => setShowHistory(value => !value)}>
        {showHistory ? 'Ocultar historial' : 'Ver historial'}
      </button>
      <button type="button" disabled={busy} onClick={() => onEdit(measure)}>Editar</button>
    </div>
  </article>;
}

function CaseDetails({ token, path, current }) {
  const [measures, setMeasures] = useState([]);
  const [recommendations, setRecommendations] = useState(null);
  const [recommendationError, setRecommendationError] = useState('');
  const [form, setForm] = useState(initialMeasure);
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    const options = { signal: controller.signal };
    setError('');
    setLoading(true);
    setRecommendationError('');
    api(token, `${path}/measures`, options)
      .then(items => { if (!controller.signal.aborted) setMeasures(items); })
      .catch(error => { if (!controller.signal.aborted) setError(error.message); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    api(token, `${path}/recommendations`, options)
      .then(items => { if (!controller.signal.aborted) setRecommendations(items); })
      .catch(error => { if (!controller.signal.aborted) setRecommendationError(error.message); });
    return () => controller.abort();
  }, [token, path, refresh]);

  function field(key, value) {
    setForm(previous => ({ ...previous, [key]: value }));
  }

  function edit(measure) {
    setEditing(measure);
    setForm({ tipo: measure.tipo, descripcion: measure.descripcion, estado: measure.estado, resultado: measure.resultado });
    setError('');
    setNotice('');
  }

  function reset() {
    setEditing(null);
    setForm(initialMeasure);
  }

  async function save(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    setNotice('');
    try {
      const endpoint = editing ? `${path}/measures/${editing.id}` : `${path}/measures`;
      const payload = editing ? { ...form, version: editing.version } : form;
      const saved = await api(token, endpoint, body(editing ? 'PUT' : 'POST', payload));
      setMeasures(items => editing ? items.map(item => item.id === saved.id ? saved : item) : [saved, ...items]);
      setNotice(editing ? 'Medida actualizada.' : 'Medida registrada.');
      reset();
    } catch (error) {
      setError(error.message);
    } finally {
      setBusy(false);
    }
  }

  return <>
    <p className="observation-text">{current.fundamento}</p>
    <p className="hint">Confirmado por {current.autor.nombre} el {formatDate(current.fechaCreacion)}.</p>
    {loading && <p role="status">Cargando seguimiento…</p>}
    <ErrorMessage message={error} />
    {notice && <p className="message success" role="status">{notice}</p>}
    <div className="entry-form">
      <div className="section-title">
        <h3>Medidas de seguimiento</h3>
        <button type="button" className="secondary" disabled={busy || loading} onClick={() => {
          reset();
          setRefresh(value => value + 1);
        }}>Actualizar</button>
      </div>
      {!loading && !error && measures.length === 0 && <p className="empty">Todavía no hay medidas registradas.</p>}
      <div className="record-list">
        {measures.map(item => <MeasureCard key={item.id} token={token} path={`${path}/measures`}
          measure={item} busy={busy} onEdit={edit} />)}
      </div>
      <form className="entry-form" onSubmit={save}>
        <h4>{editing ? 'Editar medida' : 'Nueva medida'}</h4>
        <div className="form-grid">
          <Select label="Tipo de medida" options={measureTypes} value={form.tipo} onChange={value => field('tipo', value)} />
          <Select label="Estado" options={statuses} value={form.estado} onChange={estado => {
            setForm(previous => ({ ...previous, estado, resultado: estado === 'PENDIENTE' ? 'DESCONOCIDO' : previous.resultado }));
          }} />
          <Select label="Resultado" options={outcomes} value={form.resultado} disabled={form.estado === 'PENDIENTE'}
            onChange={value => field('resultado', value)} />
        </div>
        <label>Descripción<textarea required maxLength={2000} rows={3} value={form.descripcion}
          onChange={event => field('descripcion', event.target.value)} /></label>
        <div className="actions">
          <button type="submit" className="primary" disabled={busy || loading || !form.descripcion.trim()}>
            {busy ? 'Guardando…' : editing ? 'Guardar cambios' : 'Añadir medida'}
          </button>
          {editing && <button type="button" className="secondary" disabled={busy} onClick={reset}>Cancelar</button>}
        </div>
      </form>
    </div>
    {recommendationError && <p className="message error" role="alert">No se pudo consultar la orientación. {recommendationError}</p>}
    {recommendations && <div className="entry-form">
      <h3>Orientación a partir de casos anteriores</h3>
      {recommendations.precedentes.length ? <>
        <p className="hint">Medidas aplicadas en grupos de casos similares. El equipo del centro decide qué hacer.</p>
        <div className="record-list">{recommendations.precedentes.map(item => <article className="record"
          key={`${item.medidaAplicada}-${item.coincidencias.join('-')}`}>
          <div>
            <strong>{measureTypes[item.medidaAplicada]}</strong>
            <p>Coincidencias · {item.coincidencias.map(value => factorLabels[value]).join(' y ')}</p>
            <p>{item.resultadosObservados.length
              ? item.resultadosObservados.map(value => resultLabels[value]).join(' · ')
              : 'No hay resultados agregados suficientes para mostrar.'}</p>
          </div>
        </article>)}</div>
      </> : <>
        <p>No hay precedentes comparables con medidas aplicadas.</p>
        <ul>{recommendations.pautasGenerales.map(item => <li key={item}>{item}</li>)}</ul>
      </>}
    </div>}
  </>;
}

export default function CaseFollowUp({ token, studentId, role }) {
  const path = `/students/${studentId}/confirmed-cases`;
  const [cases, setCases] = useState([]);
  const [selected, setSelected] = useState('');
  const [form, setForm] = useState(initialCase);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [refresh, setRefresh] = useState(0);
  const current = cases.find(item => String(item.id) === selected);

  useEffect(() => {
    const controller = new AbortController();
    setError('');
    setLoading(true);
    api(token, path, { signal: controller.signal }).then(items => {
      if (!controller.signal.aborted) {
        setCases(items);
        setSelected(previous => items.some(item => String(item.id) === previous) ? previous : String(items[0]?.id ?? ''));
      }
    }).catch(error => { if (!controller.signal.aborted) setError(error.message); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [token, path, refresh]);

  function field(key, value) {
    setForm(previous => ({ ...previous, [key]: value }));
  }

  async function confirmCase(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    setNotice('');
    try {
      const saved = await api(token, path, body('POST', form));
      setCases(items => [saved, ...items]);
      setSelected(String(saved.id));
      setForm(initialCase);
      setNotice('Caso confirmado registrado.');
    } catch (error) {
      setError(error.message);
    } finally {
      setBusy(false);
    }
  }

  return <section className="panel follow-up-panel" aria-labelledby="confirmed-cases-title">
    <div className="section-title"><h2 id="confirmed-cases-title">Casos confirmados y medidas</h2></div>
    <ErrorMessage message={error} />
    {error && !current && <button type="button" className="secondary" disabled={loading} onClick={() => setRefresh(value => value + 1)}>Volver a cargar</button>}
    {notice && <p className="message success" role="status">{notice}</p>}
    {loading && <p role="status">Cargando casos…</p>}
    {!loading && !error && cases.length === 0 && <p className="empty">Este estudiante todavía no tiene casos confirmados.</p>}
    {cases.length > 0 && <label>Caso confirmado
      <select value={selected} onChange={event => setSelected(event.target.value)}>
        {cases.map(item => <option key={item.id} value={item.id}>Caso {item.id} · {caseTypes[item.tipo]} · {formatDate(item.fechaCreacion)}</option>)}
      </select>
    </label>}
    {current && <CaseDetails key={current.id} token={token} path={`${path}/${current.id}`} current={current} />}
    {role === 'CENTRO' && <details className="entry-form">
      <summary>Registrar un caso confirmado</summary>
      <form onSubmit={confirmCase}>
        <p className="hint">Registra el caso cuando el centro lo haya validado según su protocolo.</p>
        <div className="form-grid">
          <Select label="Tipo de acoso" options={caseTypes} value={form.tipo} onChange={value => field('tipo', value)} />
          <Select label="¿Se ha repetido?" options={recurrences} value={form.reiteracion} onChange={value => field('reiteracion', value)} />
        </div>
        <label>Fundamento de la confirmación<textarea required maxLength={2000} rows={3}
          value={form.fundamento} onChange={event => field('fundamento', event.target.value)} /></label>
        <label className="follow-up-check">
          <input type="checkbox" checked={form.reutilizable} onChange={event => field('reutilizable', event.target.checked)} />
          Incluir sus categorías y resultados en comparaciones agrupadas
        </label>
        <button type="submit" className="primary" disabled={busy || loading || !form.fundamento.trim()}>
          {busy ? 'Registrando…' : 'Registrar caso confirmado'}
        </button>
      </form>
    </details>}
  </section>;
}
