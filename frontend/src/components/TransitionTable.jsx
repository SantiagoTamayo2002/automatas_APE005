// components/TransitionTable.jsx
// Tabla de transiciones para AFND o AFD
import React from 'react';

export default function TransitionTable({ automata, type = 'AFD', title }) {
  if (!automata) return null;
  const { states = [], alphabet = [], transitions = {}, acceptingStates = [], initialState } = automata;

  const visibleStates = states.filter(s => s !== '∅');

  return (
    <div>
      {title && (
        <div className="section-header" style={{ marginBottom: 10 }}>
          <div className="dot" />
          <span style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: '0.9rem' }}>
            {title}
          </span>
        </div>
      )}
      <div style={{ overflowX: 'auto' }}>
        <table className="data-table">
          <thead>
            <tr>
              <th style={{ minWidth: 70 }}>Estado</th>
              {alphabet.map(sym => <th key={sym}>{sym}</th>)}
              <th>¿Final?</th>
            </tr>
          </thead>
          <tbody>
            {visibleStates.map(state => {
              const row = transitions[state] || {};
              const isFinal = acceptingStates.includes(state);
              const isInitial = state === initialState;

              return (
                <tr key={state} className={isFinal ? 'final-state' : ''}>
                  <td className="state-cell">
                    {isInitial && <span style={{ color: 'var(--accent-primary)', marginRight: 4 }}>→</span>}
                    {state}
                    {isFinal && <span style={{ color: 'var(--accent-success)', marginLeft: 4 }}>*</span>}
                  </td>
                  {alphabet.map(sym => {
                    let dest;
                    if (type === 'AFND') {
                      const arr = row[sym] || [];
                      dest = arr.length === 0 ? '∅' : '{' + arr.join(',') + '}';
                    } else {
                      dest = row[sym] || '∅';
                    }
                    const isTrap = dest === '∅';
                    return (
                      <td key={sym} className={isTrap ? 'trap' : ''}>
                        {dest}
                      </td>
                    );
                  })}
                  <td>
                    {isFinal
                      ? <span className="badge badge-accept">Sí</span>
                      : <span style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>No</span>}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
