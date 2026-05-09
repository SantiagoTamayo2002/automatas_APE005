// components/AutomataVisualizer.jsx
// Visualización SVG de autómatas finitos (AFND y AFD)
import React, { useMemo } from 'react';

const NODE_R = 28;
const COLORS = {
  normal:   { fill: '#151b28', stroke: '#2a3450',  text: '#e8eaf0' },
  initial:  { fill: '#0d1e2e', stroke: '#4af0c8',  text: '#4af0c8' },
  final:    { fill: '#0d2018', stroke: '#5af07a',  text: '#5af07a' },
  both:     { fill: '#0d1e18', stroke: '#4af0c8',  text: '#4af0c8' },
  active:   { fill: '#1a2a1a', stroke: '#f0a44a',  text: '#f0a44a' },
};

/**
 * Calcula posiciones de nodos en un círculo o en línea.
 */
function computePositions(states, width, height) {
  const n = states.length;
  const cx = width / 2, cy = height / 2;
  const r = Math.min(width, height) * 0.36;

  if (n === 1) return { [states[0]]: { x: cx, y: cy } };

  const positions = {};
  // Disposición circular, empezando desde la izquierda
  states.forEach((s, i) => {
    const angle = (2 * Math.PI * i) / n - Math.PI / 2;
    positions[s] = { x: cx + r * Math.cos(angle), y: cy + r * Math.sin(angle) };
  });
  return positions;
}

/**
 * Calcula el punto de intersección de una línea con un círculo de radio r.
 */
function edgePoint(from, to, r) {
  const dx = to.x - from.x, dy = to.y - from.y;
  const len = Math.sqrt(dx * dx + dy * dy) || 1;
  return { x: from.x + (dx / len) * r, y: from.y + (dy / len) * r };
}

/**
 * Genera el path SVG de una flecha curva entre dos nodos.
 * Si es self-loop, genera un arco circular sobre el nodo.
 */
function makeArrowPath(from, to, isSelf, offset = 0) {
  if (isSelf) {
    const lx = from.x, ly = from.y - NODE_R;
    return `M ${lx - 14} ${ly + 2} C ${lx - 30} ${ly - 40} ${lx + 30} ${ly - 40} ${lx + 14} ${ly + 2}`;
  }
  const src = edgePoint(from, to, NODE_R + 2);
  const dst = edgePoint(to, from, NODE_R + 8);
  // Curvatura ligera si hay transiciones en ambas direcciones
  const mx = (src.x + dst.x) / 2 + (offset ? offset * (-(dst.y - src.y) / Math.sqrt((dst.x - src.x) ** 2 + (dst.y - src.y) ** 2 || 1)) : 0);
  const my = (src.y + dst.y) / 2 + (offset ? offset * ((dst.x - src.x) / Math.sqrt((dst.x - src.x) ** 2 + (dst.y - src.y) ** 2 || 1)) : 0);
  return offset
    ? `M ${src.x} ${src.y} Q ${mx} ${my} ${dst.x} ${dst.y}`
    : `M ${src.x} ${src.y} L ${dst.x} ${dst.y}`;
}

/**
 * Calcula el punto medio de un path curvo para colocar la etiqueta.
 */
function midpoint(from, to, isSelf, offset = 0) {
  if (isSelf) return { x: from.x, y: from.y - NODE_R - 28 };
  const src = edgePoint(from, to, NODE_R + 2);
  const dst = edgePoint(to, from, NODE_R + 8);
  const dx = dst.x - src.x, dy = dst.y - src.y;
  const len = Math.sqrt(dx * dx + dy * dy) || 1;
  const nx = -dy / len, ny = dx / len;
  return {
    x: (src.x + dst.x) / 2 + nx * (offset || 12),
    y: (src.y + dst.y) / 2 + ny * (offset || 12),
  };
}

export default function AutomataVisualizer({ automata, type = 'AFD', activeStates = [], width = 600, height = 380, title }) {
  if (!automata) return null;

  const { states = [], alphabet = [], transitions = {}, initialState, acceptingStates = [] } = automata;

  const positions = useMemo(() =>
    computePositions(states.filter(s => s !== '∅'), width, height),
    [states, width, height]
  );

  // Agrupar transiciones por (from, to) para combinar etiquetas
  const edgeMap = useMemo(() => {
    const map = {};
    states.forEach(state => {
      if (state === '∅') return;
      const row = transitions[state] || {};
      alphabet.forEach(sym => {
        const dest = type === 'AFD'
          ? (row[sym] || null)
          : null; // AFND usa listas

        if (!dest || dest === '∅') return;
        const key = `${state}→${dest}`;
        if (!map[key]) map[key] = { from: state, to: dest, symbols: [] };
        map[key].symbols.push(sym);
      });
    });

    // AFND: transitions[state][sym] = [list]
    if (type === 'AFND') {
      states.forEach(state => {
        if (state === '∅') return;
        const row = transitions[state] || {};
        alphabet.forEach(sym => {
          const dests = row[sym] || [];
          dests.forEach(dest => {
            const key = `${state}→${dest}`;
            if (!map[key]) map[key] = { from: state, to: dest, symbols: [] };
            if (!map[key].symbols.includes(sym)) map[key].symbols.push(sym);
          });
        });
      });
    }

    return map;
  }, [states, alphabet, transitions, type]);

  const edges = Object.values(edgeMap);

  const getNodeColor = (state) => {
    const isActive = activeStates.includes(state);
    const isFinal = acceptingStates.includes(state);
    const isInit  = state === initialState;
    if (isActive) return COLORS.active;
    if (isFinal && isInit) return COLORS.both;
    if (isFinal) return COLORS.final;
    if (isInit) return COLORS.initial;
    return COLORS.normal;
  };

  // Detectar pares bidireccionales para offset
  const biPairs = new Set();
  edges.forEach(e => {
    if (!e || e.from === e.to) return;
    const rev = `${e.to}→${e.from}`;
    if (edgeMap[rev]) biPairs.add(`${e.from}→${e.to}`);
  });

  return (
    <div className="automata-svg-container" style={{ width, height }}>
      {title && (
        <div style={{ position: 'absolute', top: 10, left: 14, fontSize: '0.7rem',
          fontFamily: 'var(--font-display)', color: 'var(--text-muted)', letterSpacing: '0.08em',
          textTransform: 'uppercase' }}>
          {title}
        </div>
      )}
      <svg width={width} height={height} xmlns="http://www.w3.org/2000/svg">
        <defs>
          <marker id="arrow" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
            <path d="M0,0 L0,6 L8,3 z" fill="var(--border-light)" />
          </marker>
          <marker id="arrow-active" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
            <path d="M0,0 L0,6 L8,3 z" fill="var(--accent-warn)" />
          </marker>
          <marker id="arrow-init" markerWidth="8" markerHeight="8" refX="6" refY="3" orient="auto">
            <path d="M0,0 L0,6 L8,3 z" fill="var(--accent-primary)" />
          </marker>
        </defs>

        {/* ── Edges ─── */}
        {edges.map((edge, i) => {
          if (!edge) return null;
          const { from, to, symbols } = edge;
          const fp = positions[from], tp = positions[to];
          if (!fp || !tp) return null;
          const isSelf = from === to;
          const isBi = biPairs.has(`${from}→${to}`);
          const offset = isBi ? 30 : 0;
          const pathD = makeArrowPath(fp, tp, isSelf, offset);
          const mid = midpoint(fp, tp, isSelf, offset + 16);
          const label = symbols.join(',');

          return (
            <g key={i}>
              <path d={pathD} fill="none" stroke="var(--border-light)" strokeWidth="1.5"
                markerEnd="url(#arrow)" />
              <text x={mid.x} y={mid.y} textAnchor="middle" dominantBaseline="middle"
                fontSize="10" fill="var(--accent-primary)" fontFamily="var(--font-mono)" fontWeight="600">
                {label}
              </text>
            </g>
          );
        })}

        {/* ── Initial state arrow ─── */}
        {initialState && positions[initialState] && (() => {
          const p = positions[initialState];
          return (
            <g>
              <line x1={p.x - NODE_R - 30} y1={p.y} x2={p.x - NODE_R - 4} y2={p.y}
                stroke="var(--accent-primary)" strokeWidth="1.5" markerEnd="url(#arrow-init)" />
              <text x={p.x - NODE_R - 38} y={p.y - 6} textAnchor="middle" fontSize="9"
                fill="var(--accent-primary)" fontFamily="var(--font-mono)">inicio</text>
            </g>
          );
        })()}

        {/* ── Nodes ─── */}
        {states.filter(s => s !== '∅').map(state => {
          const pos = positions[state];
          if (!pos) return null;
          const c = getNodeColor(state);
          const isFinal = acceptingStates.includes(state);

          return (
            <g key={state}>
              <circle cx={pos.x} cy={pos.y} r={NODE_R}
                fill={c.fill} stroke={c.stroke} strokeWidth="2" />
              {isFinal && (
                <circle cx={pos.x} cy={pos.y} r={NODE_R - 5}
                  fill="none" stroke={c.stroke} strokeWidth="1" strokeDasharray="2,2" />
              )}
              <text x={pos.x} y={pos.y} textAnchor="middle" dominantBaseline="middle"
                fontSize="11" fill={c.text} fontFamily="var(--font-mono)" fontWeight="700">
                {state}
              </text>
            </g>
          );
        })}
      </svg>
    </div>
  );
}
