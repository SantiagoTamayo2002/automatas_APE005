// App.jsx — Aplicación principal APE 005
import React, { useState, useEffect, useCallback } from 'react';
import { api } from './utils/api';
import AutomataVisualizer from './components/AutomataVisualizer';
import TransitionTable from './components/TransitionTable';
import SubsetStepsPanel from './components/SubsetStepsPanel';
import MinimizationPanel from './components/MinimizationPanel';
import SimulationPanel from './components/SimulationPanel';
import ExperimentalVerification from './components/ExperimentalVerification';

const TABS = [
  { id: 'afnd',       label: 'AFND Original' },
  { id: 'subset',     label: 'Conversión (Subconjuntos)' },
  { id: 'min',        label: 'Minimización' },
  { id: 'simulate',   label: 'Simulación' },
  { id: 'verify',     label: 'Verificación Experimental' },
];

export default function App() {
  const [preconfigured, setPreconfigured] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [nfa, setNfa] = useState(null);
  const [subsetResult, setSubsetResult] = useState(null);
  const [minResult, setMinResult] = useState(null);
  const [activeTab, setActiveTab] = useState('afnd');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [backendStatus, setBackendStatus] = useState('checking');

  // ── Load preconfigured ──────────────────────────────────────────────────────
  useEffect(() => {
    api.health()
      .then(() => { setBackendStatus('up'); return api.getPreconfigured(); })
      .then(setPreconfigured)
      .catch(() => setBackendStatus('down'));
  }, []);

  // ── Select automata ─────────────────────────────────────────────────────────
  const selectAutomata = useCallback((item) => {
    setSelectedId(item.id);
    setNfa(item.nfa);
    setSubsetResult(null);
    setMinResult(null);
    setActiveTab('afnd');
    setError(null);
  }, []);

  // ── Convert ─────────────────────────────────────────────────────────────────
  const runConversion = useCallback(async () => {
    if (!nfa) return;
    setLoading(true); setError(null);
    try {
      const res = await api.convert(nfa);
      setSubsetResult(res);
      setMinResult(null);
      setActiveTab('subset');
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }, [nfa]);

  // ── Minimize ─────────────────────────────────────────────────────────────────
  const runMinimization = useCallback(async () => {
    if (!subsetResult?.afd) return;
    setLoading(true); setError(null);
    try {
      const res = await api.minimize(subsetResult.afd);
      setMinResult(res);
      setActiveTab('min');
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }, [subsetResult]);

  const selected = preconfigured.find(p => p.id === selectedId);
  const afd = subsetResult?.afd || null;
  const minAfd = minResult?.minimizedAfd || null;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      {/* ── Header ─────────────────────────────────────────────────────────── */}
      <header style={{
        background: 'var(--bg-surface)',
        borderBottom: '1px solid var(--border)',
        padding: '14px 32px',
        display: 'flex', alignItems: 'center', gap: 16,
        position: 'sticky', top: 0, zIndex: 100
      }}>
        <div>
          <div style={{ fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '1.2rem',
            color: 'var(--accent-primary)', letterSpacing: '-0.02em' }}>
            APE 005
          </div>
          <div style={{ fontSize: '0.65rem', color: 'var(--text-muted)', letterSpacing: '0.1em',
            textTransform: 'uppercase' }}>
            Teoría de Autómatas y Computabilidad Avanzada
          </div>
        </div>
        <div style={{ height: 32, width: 1, background: 'var(--border)', marginLeft: 8 }} />
        <div style={{ fontSize: '0.78rem', color: 'var(--text-secondary)', flex: 1 }}>
          AFND → AFD (Subconjuntos) → AFD Minimizado
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.72rem' }}>
          <div style={{
            width: 8, height: 8, borderRadius: '50%',
            background: backendStatus === 'up' ? 'var(--accent-success)' : backendStatus === 'down' ? 'var(--accent-danger)' : 'var(--accent-warn)',
            boxShadow: backendStatus === 'up' ? '0 0 6px var(--accent-success)' : 'none'
          }} />
          <span style={{ color: 'var(--text-muted)' }}>
            Backend {backendStatus === 'up' ? 'conectado' : backendStatus === 'down' ? 'desconectado' : '...'}
          </span>
        </div>
      </header>

      <div style={{ display: 'flex', flex: 1 }}>
        {/* ── Sidebar ──────────────────────────────────────────────────────── */}
        <aside style={{
          width: 260, flexShrink: 0,
          background: 'var(--bg-surface)',
          borderRight: '1px solid var(--border)',
          padding: '20px 0', overflowY: 'auto',
          position: 'sticky', top: 57, height: 'calc(100vh - 57px)'
        }}>
          <div style={{ padding: '0 16px 12px', fontSize: '0.65rem', color: 'var(--text-muted)',
            letterSpacing: '0.12em', textTransform: 'uppercase', fontFamily: 'var(--font-display)' }}>
            Autómatas de la Práctica
          </div>

          {preconfigured.map(item => (
            <div key={item.id}
              onClick={() => selectAutomata(item)}
              style={{
                padding: '12px 16px', cursor: 'pointer',
                borderLeft: selectedId === item.id ? '3px solid var(--accent-primary)' : '3px solid transparent',
                background: selectedId === item.id ? 'rgba(74,240,200,0.06)' : 'transparent',
                transition: 'all 0.15s'
              }}>
              <div style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: '0.82rem',
                color: selectedId === item.id ? 'var(--accent-primary)' : 'var(--text-primary)' }}>
                {item.name}
              </div>
              <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)', marginTop: 3 }}>
                {item.description?.substring(0, 60)}...
              </div>
            </div>
          ))}

          {backendStatus === 'down' && (
            <div style={{ padding: '16px', margin: '12px 12px 0' }}>
              <div className="alert alert-danger" style={{ fontSize: '0.72rem' }}>
                <span>⚠</span>
                <div>Backend offline. Inicia el servidor Spring Boot en el puerto 8081.</div>
              </div>
            </div>
          )}

          {/* ── Pipeline ── */}
          {nfa && (
            <div style={{ padding: '16px 12px', borderTop: '1px solid var(--border)', marginTop: 12 }}>
              <div style={{ fontSize: '0.65rem', color: 'var(--text-muted)', letterSpacing: '0.1em',
                textTransform: 'uppercase', marginBottom: 10, fontFamily: 'var(--font-display)' }}>
                Pipeline
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                <PipelineStep done label="AFND" desc={`${nfa.states?.length} estados`} />
                <div style={{ color: 'var(--text-muted)', fontSize: '0.65rem', paddingLeft: 14 }}>↓ subconjuntos</div>
                <PipelineStep
                  done={!!subsetResult}
                  label="AFD"
                  desc={subsetResult ? `${subsetResult.afd?.states?.length} estados` : 'pendiente'}
                  action={!subsetResult ? runConversion : null}
                  actionLabel="Convertir"
                  loading={loading}
                />
                {selected?.supportsMinimization && (
                  <>
                    <div style={{ color: 'var(--text-muted)', fontSize: '0.65rem', paddingLeft: 14 }}>↓ minimizar</div>
                    <PipelineStep
                      done={!!minResult}
                      label="AFD Min"
                      desc={minResult ? `${minResult.minimizedAfd?.states?.length} estados` : 'pendiente'}
                      action={subsetResult && !minResult ? runMinimization : null}
                      actionLabel="Minimizar"
                      loading={loading}
                    />
                  </>
                )}
              </div>
            </div>
          )}
        </aside>

        {/* ── Main content ─────────────────────────────────────────────────── */}
        <main style={{ flex: 1, padding: '24px 32px', overflow: 'auto' }}>
          {!nfa ? (
            <Welcome />
          ) : (
            <>
              {/* Tabs */}
              <div className="tabs">
                {TABS.filter(t => {
                  if (t.id === 'min' && !selected?.supportsMinimization) return false;
                  return true;
                }).map(t => (
                  <button key={t.id} className={`tab-btn ${activeTab === t.id ? 'active' : ''}`}
                    onClick={() => setActiveTab(t.id)}>
                    {t.label}
                    {t.id === 'subset' && subsetResult && <span style={{ marginLeft: 6, color: 'var(--accent-success)' }}>✓</span>}
                    {t.id === 'min' && minResult && <span style={{ marginLeft: 6, color: 'var(--accent-success)' }}>✓</span>}
                  </button>
                ))}
              </div>

              {error && <div className="alert alert-danger" style={{ marginBottom: 16 }}><span>✗</span><span>{error}</span></div>}

              {/* ── AFND Tab ── */}
              {activeTab === 'afnd' && (
                <div className="fade-in">
                  <SectionTitle title="Autómata Finito No Determinista (AFND)" sub={`Q={${nfa.states?.join(', ')}} | Σ={${nfa.alphabet?.join(', ')}} | q0=${nfa.initialState} | F={${nfa.acceptingStates?.join(', ')}}`} />
                  <div className="grid-2" style={{ marginBottom: 20 }}>
                    <AutomataVisualizer automata={nfa} type="AFND" title="Diagrama AFND" width={420} height={320} />
                    <TransitionTable automata={nfa} type="AFND" title="Tabla de Transiciones" />
                  </div>
                  <div style={{ display: 'flex', gap: 10 }}>
                    <button className="btn btn-primary" onClick={runConversion} disabled={loading}>
                      {loading ? <span className="loading-spinner" /> : '→'} Convertir a AFD (Subconjuntos)
                    </button>
                  </div>
                </div>
              )}

              {/* ── Subset Tab ── */}
              {activeTab === 'subset' && (
                <div className="fade-in">
                  {!subsetResult ? (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 12, alignItems: 'flex-start' }}>
                      <div className="alert alert-info"><span>ℹ</span><span>Ejecuta la conversión para ver los resultados.</span></div>
                      <button className="btn btn-primary" onClick={runConversion} disabled={loading}>
                        {loading ? <span className="loading-spinner" /> : '→'} Ejecutar conversión
                      </button>
                    </div>
                  ) : (
                    <>
                      <SectionTitle title="AFD por Construcción de Subconjuntos"
                        sub={`${subsetResult.afd?.states?.length} estados | Estado inicial: ${subsetResult.afd?.initialState} | F={${subsetResult.afd?.acceptingStates?.join(', ')}}`} />
                      <div className="grid-2" style={{ marginBottom: 20 }}>
                        <AutomataVisualizer automata={subsetResult.afd} type="AFD" title="Diagrama AFD" width={420} height={320} />
                        <TransitionTable automata={subsetResult.afd} type="AFD" title="Tabla de Transiciones AFD" />
                      </div>
                      <SubsetStepsPanel result={subsetResult} />
                      {selected?.supportsMinimization && (
                        <div style={{ marginTop: 16 }}>
                          <button className="btn btn-violet" onClick={runMinimization} disabled={loading || !!minResult}>
                            {loading ? <span className="loading-spinner" /> : '⊡'}{' '}
                            {minResult ? 'Minimización completada ✓' : 'Minimizar AFD'}
                          </button>
                        </div>
                      )}
                    </>
                  )}
                </div>
              )}

              {/* ── Minimization Tab ── */}
              {activeTab === 'min' && selected?.supportsMinimization && (
                <div className="fade-in">
                  {!minResult ? (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 12, alignItems: 'flex-start' }}>
                      <div className="alert alert-info"><span>ℹ</span><span>Primero ejecuta la conversión a AFD, luego minimiza.</span></div>
                      {subsetResult && (
                        <button className="btn btn-violet" onClick={runMinimization} disabled={loading}>
                          {loading ? <span className="loading-spinner" /> : '⊡'} Minimizar AFD
                        </button>
                      )}
                    </div>
                  ) : (
                    <>
                      <SectionTitle title="AFD Minimizado"
                        sub={`${minResult.minimizedAfd?.states?.length} estados | F={${minResult.minimizedAfd?.acceptingStates?.join(', ')}} | ${subsetResult?.afd?.states?.length - minResult.minimizedAfd?.states?.length} estado(s) reducido(s)`} />
                      <div className="grid-2" style={{ marginBottom: 20 }}>
                        <AutomataVisualizer automata={minResult.minimizedAfd} type="AFD" title="Diagrama AFD Min" width={420} height={320} />
                        <TransitionTable automata={minResult.minimizedAfd} type="AFD" title="Tabla AFD Minimizado" />
                      </div>
                      <MinimizationPanel result={minResult} />
                    </>
                  )}
                </div>
              )}

              {/* ── Simulation Tab ── */}
              {activeTab === 'simulate' && (
                <div className="fade-in">
                  <SectionTitle title="Simulación de Cadenas" sub="Prueba una cadena sobre los tres autómatas y compara los resultados" />
                  <SimulationPanel
                    nfa={nfa} afd={afd} minAfd={minAfd}
                    supportsMinimization={selected?.supportsMinimization}
                  />
                </div>
              )}

              {/* ── Verify Tab ── */}
              {activeTab === 'verify' && (
                <div className="fade-in">
                  <SectionTitle title="Verificación Experimental" sub="Suite de 20 cadenas predefinidas — valida equivalencia entre AFND, AFD y AFD minimizado" />
                  <ExperimentalVerification
                    nfa={nfa} afd={afd} minAfd={minAfd}
                    automataId={selectedId}
                    supportsMinimization={selected?.supportsMinimization}
                  />
                </div>
              )}
            </>
          )}
        </main>
      </div>
    </div>
  );
}

// ─── Subcomponentes ───────────────────────────────────────────────────────────

function Welcome() {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center',
      justifyContent: 'center', minHeight: '60vh', gap: 24, textAlign: 'center' }}>
      <div style={{
        width: 80, height: 80, borderRadius: '50%',
        background: 'rgba(74,240,200,0.1)',
        border: '2px solid rgba(74,240,200,0.3)',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        fontSize: '2.2rem',
        boxShadow: '0 0 40px rgba(74,240,200,0.1)'
      }}>⊛</div>
      <div>
        <h1 style={{ fontFamily: 'var(--font-display)', fontSize: '2rem', fontWeight: 800,
          background: 'linear-gradient(135deg, var(--accent-primary), var(--accent-secondary))',
          WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>
          APE 005 — Autómatas Finitos
        </h1>
        <p style={{ color: 'var(--text-secondary)', marginTop: 8, fontSize: '0.88rem', maxWidth: 480 }}>
          Conversión AFND → AFD mediante construcción de subconjuntos y minimización por tabla de equivalencia de pares.
        </p>
      </div>
      <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
        ← Selecciona un autómata del panel izquierdo para comenzar
      </div>
      <div style={{ display: 'flex', gap: 16, flexWrap: 'wrap', justifyContent: 'center', maxWidth: 600 }}>
        {[
          { icon: '🧬', label: 'Bioinformática', desc: 'K G X* F' },
          { icon: '📡', label: 'IoT Telemetría', desc: 'HDR (TEMP|HUM)* CRC' },
          { icon: '🛒', label: 'Comportamiento Usuario', desc: 'HOME SEARCH+ CART' },
        ].map(({ icon, label, desc }) => (
          <div key={label} className="card" style={{ width: 165, padding: '16px', textAlign: 'center' }}>
            <div style={{ fontSize: '1.6rem', marginBottom: 6 }}>{icon}</div>
            <div style={{ fontFamily: 'var(--font-display)', fontWeight: 700, fontSize: '0.82rem' }}>{label}</div>
            <div style={{ color: 'var(--accent-primary)', fontSize: '0.72rem', marginTop: 4 }}>{desc}</div>
          </div>
        ))}
      </div>
    </div>
  );
}

function SectionTitle({ title, sub }) {
  return (
    <div style={{ marginBottom: 20 }}>
      <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '1.15rem', fontWeight: 800,
        color: 'var(--text-primary)', lineHeight: 1.3 }}>{title}</h2>
      {sub && <div style={{ color: 'var(--text-secondary)', fontSize: '0.76rem', marginTop: 4,
        fontFamily: 'var(--font-mono)' }}>{sub}</div>}
    </div>
  );
}

function PipelineStep({ done, label, desc, action, actionLabel, loading }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
      <div style={{
        width: 18, height: 18, borderRadius: '50%', flexShrink: 0,
        background: done ? 'rgba(90,240,122,0.2)' : 'rgba(74,240,200,0.08)',
        border: `1px solid ${done ? 'var(--accent-success)' : 'var(--border-light)'}`,
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        fontSize: '0.6rem', color: done ? 'var(--accent-success)' : 'var(--text-muted)'
      }}>
        {done ? '✓' : '○'}
      </div>
      <div style={{ flex: 1 }}>
        <div style={{ fontSize: '0.78rem', fontWeight: 700,
          color: done ? 'var(--text-primary)' : 'var(--text-secondary)' }}>{label}</div>
        <div style={{ fontSize: '0.66rem', color: 'var(--text-muted)' }}>{desc}</div>
      </div>
      {action && (
        <button className="btn btn-sm btn-primary" onClick={action} disabled={loading}>
          {loading ? <span className="loading-spinner" /> : actionLabel}
        </button>
      )}
    </div>
  );
}
