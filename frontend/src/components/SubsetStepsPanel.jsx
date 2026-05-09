// components/SubsetStepsPanel.jsx
// Muestra los pasos del algoritmo de construcción de subconjuntos
import React, { useState } from 'react';

export default function SubsetStepsPanel({ result }) {
  const [expanded, setExpanded] = useState(null);
  if (!result) return null;
  const { steps = [], subsetTable = [] } = result;

  return (
    <div className="fade-in">
      {/* ── Tabla final de subconjuntos ── */}
      <div className="section-header">
        <div className="dot" />
        <span style={{ fontFamily: 'var(--font-display)', fontWeight: 700 }}>
          Tabla de Equivalencias (Subconjuntos)
        </span>
      </div>
      <div style={{ overflowX: 'auto', marginBottom: 20 }}>
        <table className="data-table">
          <thead>
            <tr>
              <th>Renombre</th>
              <th>Estados AFND</th>
              {subsetTable[0] && Object.keys(subsetTable[0].transitions || {}).map(sym =>
                <th key={sym}>{sym}</th>
              )}
              <th>¿Final?</th>
            </tr>
          </thead>
          <tbody>
            {subsetTable.map(row => (
              <tr key={row.name} className={row.final ? 'final-state' : ''}>
                <td className="state-cell">{row.name}</td>
                <td>
                  <span style={{ color: 'var(--text-secondary)', fontSize: '0.78rem' }}>
                    {'{' + (row.states || []).join(',') + '}'}
                  </span>
                </td>
                {Object.values(row.transitions || {}).map((dest, i) => (
                  <td key={i} className={dest === '∅' ? 'trap' : ''}>
                    {dest === '∅' ? '∅' : <span className="tag">{dest}</span>}
                  </td>
                ))}
                <td>
                  {row.final
                    ? <span className="badge badge-accept">Sí</span>
                    : <span style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>No</span>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* ── Pasos detallados ── */}
      <div className="section-header" style={{ marginTop: 8 }}>
        <div className="dot" style={{ background: 'var(--accent-secondary)', boxShadow: '0 0 8px var(--accent-secondary)' }} />
        <span style={{ fontFamily: 'var(--font-display)', fontWeight: 700 }}>
          Pasos del Algoritmo ({steps.length} subconjuntos procesados)
        </span>
      </div>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
        {steps.map(step => (
          <div key={step.stepNumber} className="card" style={{ padding: '10px 14px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10, cursor: 'pointer' }}
              onClick={() => setExpanded(expanded === step.stepNumber ? null : step.stepNumber)}>
              <span className="step-badge">{step.stepNumber + 1}</span>
              <span style={{ fontWeight: 700, color: 'var(--accent-primary)' }}>{step.subsetName}</span>
              <span style={{ color: 'var(--text-secondary)', fontSize: '0.78rem' }}>
                = {'{' + step.subsetStates.join(',') + '}'}
              </span>
              <span style={{ marginLeft: 'auto', color: 'var(--text-muted)', fontSize: '0.75rem' }}>
                {expanded === step.stepNumber ? '▲' : '▼'}
              </span>
            </div>
            {expanded === step.stepNumber && (
              <div style={{ marginTop: 10, paddingTop: 10, borderTop: '1px solid var(--border)' }}>
                <table className="data-table" style={{ fontSize: '0.76rem' }}>
                  <thead>
                    <tr>
                      <th>Símbolo</th>
                      <th>Estados alcanzados</th>
                      <th>Renombre</th>
                    </tr>
                  </thead>
                  <tbody>
                    {Object.entries(step.transitions || {}).map(([sym, dests]) => (
                      <tr key={sym}>
                        <td><span className="tag">{sym}</span></td>
                        <td style={{ color: 'var(--text-secondary)' }}>
                          {dests.length === 0 ? '∅' : '{' + dests.join(',') + '}'}
                        </td>
                        <td>
                          {(step.namedTransitions || {})[sym] === '∅'
                            ? <span className="trap">∅</span>
                            : <span className="tag">{(step.namedTransitions || {})[sym]}</span>}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
