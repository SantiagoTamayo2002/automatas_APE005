// components/SimulationPanel.jsx
import React, { useState } from 'react';
import { api } from '../utils/api';

export default function SimulationPanel({ nfa, afd, minAfd, supportsMinimization }) {
  const [input, setInput] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const canRun = nfa && afd && (supportsMinimization ? minAfd : true) && input.trim();

  const run = async () => {
    if (!canRun) return;
    setLoading(true);
    setError(null);
    try {
      const body = { nfa, afd, minAfd: minAfd || afd, input: input.trim() };
      const res = await api.simulateAll(body);
      setResult(res);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  const placeholder = nfa?.alphabet?.length
    ? (nfa.alphabet[0].length > 1
      ? nfa.alphabet.slice(0, 2).join(' ') + ' ...'
      : nfa.alphabet.join(''))
    : 'cadena de prueba';

  return (
    <div className="fade-in">
      <div style={{ display: 'flex', gap: 8, marginBottom: 20 }}>
        <input
          className="input"
          value={input}
          onChange={e => setInput(e.target.value)}
          placeholder={`Ej: ${placeholder}`}
          onKeyDown={e => e.key === 'Enter' && run()}
        />
        <button className="btn btn-primary" onClick={run} disabled={!canRun || loading}>
          {loading ? <span className="loading-spinner" /> : '▶ Simular'}
        </button>
      </div>

      {!nfa && (
        <div className="alert alert-warn">
          <span>⚠</span><span>Selecciona un autómata y ejecuta la conversión primero.</span>
        </div>
      )}

      {error && <div className="alert alert-danger"><span>✗</span><span>{error}</span></div>}

      {result && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {/* ── Resultado visual rápido ── */}
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
            {[
              { label: 'AFND', r: result.nfaResult },
              { label: 'AFD', r: result.afdResult },
              ...(supportsMinimization ? [{ label: 'AFD Min', r: result.minResult }] : []),
            ].map(({ label, r }) => r && (
              <div key={label} className="card card-elevated" style={{
                flex: 1, minWidth: 180,
                padding: '14px 16px',
                borderColor: r.accepted ? 'rgba(90,240,122,0.3)' : 'rgba(240,90,90,0.3)',
                background: r.accepted ? 'rgba(90,240,122,0.05)' : 'rgba(240,90,90,0.05)'
              }}>
                <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)', marginBottom: 4,
                  fontFamily: 'var(--font-display)', letterSpacing: '0.06em', textTransform: 'uppercase' }}>
                  {label}
                </div>
                <div style={{ fontSize: '1.3rem', fontWeight: 800,
                  color: r.accepted ? 'var(--accent-success)' : 'var(--accent-danger)',
                  fontFamily: 'var(--font-display)' }}>
                  {r.accepted ? 'ACEPTADA' : 'RECHAZADA'}
                </div>
                <div style={{ fontSize: '0.72rem', color: 'var(--text-secondary)', marginTop: 4 }}>
                  Estado final: <span style={{ color: 'var(--accent-primary)' }}>{r.finalState}</span>
                </div>
              </div>
            ))}
          </div>

          {/* ── Consistencia ── */}
          <div className={`alert ${result.allEqual ? 'alert-success' : 'alert-danger'}`}>
            <span>{result.allEqual ? '✓' : '✗'}</span>
            <span>
              {result.allEqual
                ? 'Los tres autómatas producen el mismo resultado — equivalencia verificada.'
                : '¡Inconsistencia detectada! Los autómatas difieren en este input.'}
            </span>
          </div>

          {/* ── Trayectoria ── */}
          <SimPath result={result.nfaResult} label="Trayectoria AFND" />
          <SimPath result={result.afdResult} label="Trayectoria AFD" />
          {supportsMinimization && <SimPath result={result.minResult} label="Trayectoria AFD Minimizado" />}
        </div>
      )}
    </div>
  );
}

function SimPath({ result, label }) {
  const [open, setOpen] = useState(false);
  if (!result) return null;

  return (
    <div className="card" style={{ padding: '10px 14px' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 8, cursor: 'pointer' }}
        onClick={() => setOpen(!open)}>
        <span style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: '0.83rem' }}>
          {label}
        </span>
        <span className={`badge ${result.accepted ? 'badge-accept' : 'badge-reject'}`}>
          {result.accepted ? 'Accept' : 'Reject'}
        </span>
        <span style={{ marginLeft: 'auto', color: 'var(--text-muted)', fontSize: '0.75rem' }}>
          {open ? '▲' : '▼ ver pasos'}
        </span>
      </div>
      {open && (
        <div style={{ marginTop: 10, paddingTop: 10, borderTop: '1px solid var(--border)' }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 4 }}>
            {result.path?.map((step, i) => (
              <React.Fragment key={i}>
                <span className="tag">{step.currentState}</span>
                <span style={{ color: 'var(--accent-warn)', fontSize: '0.7rem', fontWeight: 700 }}>
                  ─{step.symbol}→
                </span>
                <span className="tag" style={{
                  borderColor: i === result.path.length - 1 ? 'rgba(74,240,200,0.5)' : undefined,
                  background: i === result.path.length - 1 ? 'rgba(74,240,200,0.15)' : undefined
                }}>
                  {step.nextState}
                </span>
              </React.Fragment>
            ))}
          </div>
          <div style={{ marginTop: 8, fontSize: '0.76rem', color: 'var(--text-secondary)' }}>
            {result.description}
          </div>
        </div>
      )}
    </div>
  );
}
