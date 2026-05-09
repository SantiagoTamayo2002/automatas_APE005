// components/ExperimentalVerification.jsx
import React, { useState } from 'react';
import { api } from '../utils/api';

export default function ExperimentalVerification({ nfa, afd, minAfd, automataId, supportsMinimization }) {
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [customInput, setCustomInput] = useState('');

  const canRun = nfa && afd && (supportsMinimization ? minAfd : true);

  const run = async () => {
    if (!canRun) return;
    setLoading(true);
    setError(null);
    try {
      const strings = await api.getTestStrings(automataId);
      const body = { nfa, afd, minAfd: minAfd || afd, testStrings: strings };
      const res = await api.verify(body);
      setResult(res);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fade-in">
      <div style={{ display: 'flex', gap: 10, marginBottom: 18, alignItems: 'center', flexWrap: 'wrap' }}>
        <button className="btn btn-primary" onClick={run} disabled={!canRun || loading}>
          {loading ? <><span className="loading-spinner" /> Ejecutando...</> : '⚡ Correr 20 cadenas de prueba'}
        </button>
        <span style={{ color: 'var(--text-muted)', fontSize: '0.78rem' }}>
          Cadenas predefinidas de la práctica APE 005
        </span>
      </div>

      {!canRun && (
        <div className="alert alert-warn">
          <span>⚠</span><span>Ejecuta primero la conversión AFND → AFD (y minimización si aplica).</span>
        </div>
      )}

      {error && <div className="alert alert-danger"><span>✗</span><span>{error}</span></div>}

      {result && (
        <div className="fade-in">
          {/* ── Resumen ── */}
          <div style={{ display: 'flex', gap: 12, marginBottom: 18, flexWrap: 'wrap' }}>
            <div className="card" style={{ flex: 1, padding: '14px 18px', textAlign: 'center' }}>
              <div style={{ fontSize: '2rem', fontWeight: 800, fontFamily: 'var(--font-display)',
                color: 'var(--accent-primary)' }}>{result.totalTests}</div>
              <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>Total cadenas</div>
            </div>
            <div className="card" style={{ flex: 1, padding: '14px 18px', textAlign: 'center',
              background: result.equivalenceVerified ? 'rgba(90,240,122,0.06)' : 'rgba(240,90,90,0.06)',
              borderColor: result.equivalenceVerified ? 'rgba(90,240,122,0.3)' : 'rgba(240,90,90,0.3)' }}>
              <div style={{ fontSize: '2rem', fontWeight: 800, fontFamily: 'var(--font-display)',
                color: result.equivalenceVerified ? 'var(--accent-success)' : 'var(--accent-danger)' }}>
                {result.consistentTests}/{result.totalTests}
              </div>
              <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>Consistentes</div>
            </div>
            <div className="card" style={{ flex: 2, padding: '14px 18px', display: 'flex',
              alignItems: 'center', gap: 12,
              background: result.equivalenceVerified ? 'rgba(90,240,122,0.06)' : 'rgba(240,90,90,0.06)',
              borderColor: result.equivalenceVerified ? 'rgba(90,240,122,0.3)' : 'rgba(240,90,90,0.3)' }}>
              <span style={{ fontSize: '2rem' }}>{result.equivalenceVerified ? '✅' : '❌'}</span>
              <div>
                <div style={{ fontFamily: 'var(--font-display)', fontWeight: 700,
                  color: result.equivalenceVerified ? 'var(--accent-success)' : 'var(--accent-danger)' }}>
                  {result.equivalenceVerified ? 'EQUIVALENCIA VERIFICADA' : 'INCONSISTENCIA DETECTADA'}
                </div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', marginTop: 2 }}>
                  {result.equivalenceVerified
                    ? 'AFND, AFD y AFD minimizado reconocen exactamente el mismo lenguaje.'
                    : 'Revisar los autómatas — hay cadenas que producen resultados diferentes.'}
                </div>
              </div>
            </div>
          </div>

          {/* ── Tabla de resultados ── */}
          <div style={{ overflowX: 'auto' }}>
            <table className="data-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Cadena de prueba</th>
                  <th>AFND</th>
                  <th>AFD</th>
                  {supportsMinimization && <th>AFD Min</th>}
                  <th>Consistente</th>
                </tr>
              </thead>
              <tbody>
                {(result.rows || []).map((row, i) => (
                  <tr key={i} style={{ background: !row.consistent ? 'rgba(240,90,90,0.04)' : undefined }}>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.72rem' }}>{i + 1}</td>
                    <td style={{ fontWeight: 600, maxWidth: 240, overflowX: 'auto', whiteSpace: 'nowrap' }}>
                      {row.input}
                    </td>
                    <td><span className={`badge ${row.nfaResult === 'Accept' ? 'badge-accept' : 'badge-reject'}`}>{row.nfaResult}</span></td>
                    <td><span className={`badge ${row.afdResult === 'Accept' ? 'badge-accept' : 'badge-reject'}`}>{row.afdResult}</span></td>
                    {supportsMinimization && (
                      <td><span className={`badge ${row.minResult === 'Accept' ? 'badge-accept' : 'badge-reject'}`}>{row.minResult}</span></td>
                    )}
                    <td>
                      {row.consistent
                        ? <span style={{ color: 'var(--accent-success)' }}>✓</span>
                        : <span style={{ color: 'var(--accent-danger)', fontWeight: 700 }}>✗</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
