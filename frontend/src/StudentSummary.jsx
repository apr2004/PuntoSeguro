import React, { useState } from 'react';
import { api } from './api';

export default function StudentSummary({ studentId, token }) {
  const [focus, setFocus] = useState('');
  const [summary, setSummary] = useState(null);
  const [pending, setPending] = useState(false);
  const [error, setError] = useState('');

  async function generate(event) {
    event.preventDefault();
    setPending(true);
    setError('');
    setSummary(null);

    try {
      setSummary(await api(token, `/students/${studentId}/ai-summary`, {
        method: 'POST',
        body: JSON.stringify({ focoConsulta: focus.trim() }),
      }));
    } catch (failure) {
      setError(failure.message);
    } finally {
      setPending(false);
    }
  }

  return (
    <section className="panel" aria-labelledby="student-summary-title">
      <h2 id="student-summary-title">Síntesis con IA</h2>
      <p className="hint">Demo para fichas ficticias. Revisa las pautas antes de aplicarlas.</p>
      <form className="entry-form" onSubmit={generate}>
        <label>
          Foco de la consulta (opcional)
          <textarea maxLength={500} rows={2} value={focus} disabled={pending}
            onChange={event => setFocus(event.target.value)} />
        </label>
        <div className="actions">
          <button type="submit" className="primary" disabled={pending}>Generar síntesis</button>
        </div>
      </form>
      {pending && <p role="status">Generando síntesis…</p>}
      {error && <p className="message error" role="alert">{error}</p>}
      {summary && (
        <div aria-live="polite">
          <p>{summary.resumenContextual}</p>
          {summary.senalesDetectadas.length > 0 && <>
            <h3>Señales detectadas</h3>
            <ul>{summary.senalesDetectadas.map(({ descripcion, referencias }, index) => (
              <li key={index}>{descripcion} <small>({referencias.join(', ')})</small></li>
            ))}</ul>
          </>}
          {summary.pautasOrientativas.length > 0 && <>
            <h3>Pautas orientativas</h3>
            <ul>{summary.pautasOrientativas.map((pauta, index) => <li key={index}>{pauta}</li>)}</ul>
          </>}
          {summary.limitacionDatos && <p><strong>Limitación de los datos.</strong> {summary.limitacionDatos}</p>}
        </div>
      )}
    </section>
  );
}