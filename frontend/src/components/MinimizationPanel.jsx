// components/MinimizationPanel.jsx
// Muestra la tabla de pares y los pasos de minimización
import React, { useState } from 'react';

export default function MinimizationPanel({ result }) {
  const [showPairs, setShowPairs] = useState(true);
  if (!result) return null;
  const { pairTable = [], iterations = [], mergedStates = {}, message } = result;

  const equivalent = pairTable.filter(p => !p.distinguished);
  const distinguished = pairTable.filter(p => p.distinguished);

  if (message) {
    return (
      <div className="alert alert-info fade-in">
        <span>ℹ️</span>
        <span>{message}</span>
      </div>
    );
  }

  return (
    <div className="fade-in">
      {/* ── Resumen ── */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 18, flexWrap: 'wrap' }}>
        <div className="card" style={{ flex: 1, minWidth: 150, padding: '12px 16px', textAlign: 'center' }}>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, color: 'var(--accent-primary)' }}>
            {pairTable.length}
          </div>
          <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)', marginTop: 2 }}>Total pares</div>
        </div>
        <div className="card" style={{ flex: 1, minWidth: 150, padding: '12px 16px', textAlign: 'center' }}>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, color: 'var(--accent-danger)' }}>
            {distinguished.length}
          </div>
          <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)', marginTop: 2 }}>Distinguibles (X)</div>
        </div>
        <div className="card" style={{ flex: 1, minWidth: 150, padding: '12px 16px', textAlign: 'center' }}>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, color: 'var(--accent-success)' }}>
            {equivalent.length}
          </div>
          <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)', marginTop: 2 }}>Equivalentes (≡)</div>
        </div>
        <div className="card" style={{ flex: 1, minWidth: 150, padding: '12px 16px', textAlign: 'center' }}>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, color: 'var(--accent-warn)' }}>
            {Object.keys(mergedStates).filter(k => (mergedStates[k] || []).length > 1).length}
          </div>
          <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)', marginTop: 2 }}>Estados fusionados</div>
        </div>
      </div>

      {/* ── Estados equivalentes ── */}
      {equivalent.length > 0 && (
        <div className="alert alert-success" style={{ marginBottom: 14 }}>
          <span>✓</span>
          <div>
            <strong>Pares equivalentes detectados: </strong>
            {equivalent.map(p => `(${p.stateA}, ${p.stateB})`).join(', ')} → serán fusionados.
          </div>
        </div>
      )}

      {/* ── Tabs ── */}
      <div className="tabs">
        <button className={`tab-btn ${showPairs ? 'active' : ''}`} onClick={() => setShowPairs(true)}>
          Tabla de Pares
        </button>
        <button className={`tab-btn ${!showPairs ? 'active' : ''}`} onClick={() => setShowPairs(false)}>
          Iteraciones ({iterations.length})
        </button>
      </div>

      {showPairs ? (
        /* ── Tabla de pares ── */
        <div style={{ overflowX: 'auto' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Par</th>
                <th>Tipo</th>
                <th>Resultado</th>
                <th>Iteración</th>
                <th>Razón</th>
              </tr>
            </thead>
            <tbody>
              {pairTable.map((entry, i) => (
                <tr key={i}>
                  <td style={{ fontWeight: 700 }}>({entry.stateA}, {entry.stateB})</td>
                  <td style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>
                    NF–NF {/* simplificado */}
                  </td>
                  <td>
                    {entry.distinguished
                      ? <span style={{ color: 'var(--accent-danger)', fontWeight: 700 }}>✗ Distinguibles</span>
                      : <span style={{ color: 'var(--accent-success)', fontWeight: 700 }}>≡ Equivalentes</span>}
                  </td>
                  <td style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>
                    {entry.markedInIteration >= 0 ? `Iter. ${entry.markedInIteration}` : '—'}
                  </td>
                  <td style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>
                    {entry.reason}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        /* ── Iteraciones ── */
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {iterations.map(iter => (
            <div key={iter.iteration} className="card" style={{ padding: '10px 14px' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 6 }}>
                <span className="step-badge">{iter.iteration}</span>
                <span style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: '0.85rem' }}>
                  {iter.iteration === 0 ? 'Iteración 0 — Estado inicial' : `Iteración ${iter.iteration}`}
                </span>
              </div>
              <div style={{ fontSize: '0.78rem', color: 'var(--text-secondary)', marginBottom: 6 }}>
                {iter.description}
              </div>
              {iter.newlyMarked?.length > 0 ? (
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 4 }}>
                  {iter.newlyMarked.map((item, j) => (
                    <span key={j} style={{
                      padding: '2px 8px', borderRadius: 4,
                      background: 'rgba(240,90,90,0.12)',
                      border: '1px solid rgba(240,90,90,0.3)',
                      color: 'var(--accent-danger)',
                      fontSize: '0.72rem', fontWeight: 600
                    }}>{item}</span>
                  ))}
                </div>
              ) : (
                <span style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>
                  Sin nuevos pares marcados — algoritmo convergió.
                </span>
              )}
            </div>
          ))}
        </div>
      )}

      {/* ── Estados fusionados ── */}
      {Object.keys(mergedStates).length > 0 && (
        <div style={{ marginTop: 18 }}>
          <div className="section-header">
            <div className="dot" style={{ background: 'var(--accent-warn)', boxShadow: '0 0 8px var(--accent-warn)' }} />
            <span style={{ fontFamily: 'var(--font-display)', fontWeight: 700 }}>Fusiones de Estados</span>
          </div>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            {Object.entries(mergedStates).map(([newName, members]) => (
              <div key={newName} className="card" style={{ padding: '8px 14px', display: 'flex', alignItems: 'center', gap: 8 }}>
                <span style={{ color: 'var(--accent-warn)', fontWeight: 700 }}>{newName}</span>
                <span style={{ color: 'var(--text-muted)' }}>←</span>
                <span style={{ color: 'var(--text-secondary)', fontSize: '0.78rem' }}>
                  {'{' + members.join(', ') + '}'}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
