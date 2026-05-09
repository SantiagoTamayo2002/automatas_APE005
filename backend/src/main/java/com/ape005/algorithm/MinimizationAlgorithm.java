package com.ape005.algorithm;

import com.ape005.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación manual del algoritmo de minimización de AFD mediante
 * tabla de equivalencia de pares de estados (Table-Filling Algorithm).
 *
 * Algoritmo:
 *  Paso 0: Marcar X todos los pares (estado_final, estado_no_final).
 *  Iteración k: Para cada par (p,q) no marcado, si existe símbolo a tal que
 *               (δ(p,a), δ(q,a)) ya está marcado → marcar (p,q).
 *  Repetir hasta que ningún nuevo par sea marcado.
 *  Los pares no marcados al final son equivalentes → se fusionan.
 *
 * Complejidad: O(n² × |Σ|) por iteración, O(n²) iteraciones en el peor caso → O(n⁴×|Σ|).
 * El algoritmo de Hopcroft es más eficiente O(n log n), pero este es más didáctico.
 */
public class MinimizationAlgorithm {

    /** Constante para representar el estado trampa */
    private static final String TRAP = "∅";

    /**
     * Minimiza un AFD usando la tabla de equivalencia de pares.
     *
     * @param afd El AFD a minimizar (debe ser completo o se tratarán transiciones
     *            faltantes como estado trampa no final)
     * @return MinimizationResult con el AFD minimizado y los pasos del algoritmo
     */
    public MinimizationResult minimize(AFD afd) {
        MinimizationResult result = new MinimizationResult();

        List<String> states = new ArrayList<>(afd.getStates());
        // Excluir el estado trampa ∅ si está presente como estado explícito
        states.removeIf(s -> s.equals(TRAP));

        List<String> alphabet = afd.getAlphabet();
        List<String> accepting = afd.getAcceptingStates();

        int n = states.size();

        if (n <= 1) {
            result.setMinimizedAfd(afd);
            result.setMessage("El AFD ya tiene un solo estado; ya está minimizado.");
            return result;
        }

        // ── Construir tabla de pares ─────────────────────────────────────────
        // distinguished[i][j] = true  → par (states[i], states[j]) está marcado X
        // Siempre usamos i < j para evitar duplicados
        boolean[][] distinguished = new boolean[n][n];
        // Iteración en que fue marcado: 0 = iter inicial, ≥1 = iteración k
        int[][] markedAt = new int[n][n];
        for (int[] row : markedAt) Arrays.fill(row, -1); // -1 = no marcado

        List<MinimizationResult.IterationStep> iterations = new ArrayList<>();

        // ── Paso 0: marcar pares (final, no-final) ───────────────────────────
        MinimizationResult.IterationStep iter0 = new MinimizationResult.IterationStep();
        iter0.setIteration(0);
        iter0.setDescription("Marcar pares (estado_final, estado_no_final) desde iteración 0");
        List<String> markedIter0 = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                boolean iFinal = accepting.contains(states.get(i));
                boolean jFinal = accepting.contains(states.get(j));
                if (iFinal != jFinal) {
                    distinguished[i][j] = true;
                    markedAt[i][j] = 0;
                    markedIter0.add("(" + states.get(i) + "," + states.get(j) + ")");
                }
            }
        }

        iter0.setNewlyMarked(markedIter0);
        iterations.add(iter0);

        // ── Iteraciones ───────────────────────────────────────────────────────
        boolean changed = true;
        int iteration = 1;

        while (changed) {
            changed = false;
            MinimizationResult.IterationStep iterK = new MinimizationResult.IterationStep();
            iterK.setIteration(iteration);
            List<String> markedThisIter = new ArrayList<>();

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (distinguished[i][j]) continue; // ya marcado

                    String p = states.get(i);
                    String q = states.get(j);

                    // Evaluar cada símbolo
                    for (String symbol : alphabet) {
                        String dp = transition(afd, p, symbol);
                        String dq = transition(afd, q, symbol);

                        if (areDistinguished(dp, dq, states, distinguished, accepting)) {
                            distinguished[i][j] = true;
                            markedAt[i][j] = iteration;
                            changed = true;
                            markedThisIter.add("(" + p + "," + q + ") por " + symbol);
                            break;
                        }
                    }
                }
            }

            iterK.setNewlyMarked(markedThisIter);
            iterK.setDescription("Iteración " + iteration + ": " + markedThisIter.size() + " pares nuevamente marcados.");
            iterations.add(iterK);
            iteration++;

            if (markedThisIter.isEmpty()) break; // convergió
        }

        result.setIterations(iterations);

        // ── Construir tabla de pares para visualización ───────────────────────
        List<MinimizationResult.PairEntry> pairTable = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                MinimizationResult.PairEntry entry = new MinimizationResult.PairEntry();
                entry.setStateA(states.get(i));
                entry.setStateB(states.get(j));
                entry.setDistinguished(distinguished[i][j]);
                entry.setMarkedInIteration(markedAt[i][j]);

                if (!distinguished[i][j]) {
                    entry.setReason("Equivalentes - ninguna cadena los distingue");
                } else if (markedAt[i][j] == 0) {
                    boolean iFinal = accepting.contains(states.get(i));
                    boolean jFinal = accepting.contains(states.get(j));
                    entry.setReason((iFinal ? "Final" : "No-final") + " vs " + (jFinal ? "Final" : "No-final"));
                } else {
                    entry.setReason("Distinguidos en iteración " + markedAt[i][j]);
                }
                pairTable.add(entry);
            }
        }
        result.setPairTable(pairTable);

        // ── Identificar clases de equivalencia (Union-Find simple) ────────────
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (!distinguished[i][j]) {
                    union(parent, i, j);
                }
            }
        }

        // Agrupar estados por clase de equivalencia
        Map<Integer, List<String>> classes = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            classes.computeIfAbsent(root, k -> new ArrayList<>()).add(states.get(i));
        }

        // Si todas las clases tienen exactamente un estado, ya es mínimo
        boolean alreadyMinimal = classes.values().stream().allMatch(c -> c.size() == 1);
        if (alreadyMinimal) {
            result.setMinimizedAfd(afd);
            result.setMessage("El AFD ya es mínimo. Todos los pares son distinguibles.");
            return result;
        }

        // ── Construir AFD minimizado ───────────────────────────────────────────
        // Nombrar nuevos estados
        Map<Integer, String> classToNewName = new LinkedHashMap<>();
        Map<String, List<String>> mergedStates = new LinkedHashMap<>();
        int nameCounter = 0;

        // El estado inicial determina Q0
        String initialState = afd.getInitialState();
        int initialIdx = states.indexOf(initialState);
        int initialRoot = find(parent, initialIdx);

        // Aseguramos que el estado inicial sea Q0
        classToNewName.put(initialRoot, "Q0");
        mergedStates.put("Q0", classes.get(initialRoot));
        nameCounter = 1;

        for (Map.Entry<Integer, List<String>> entry : classes.entrySet()) {
            if (entry.getKey() == initialRoot) continue;
            List<String> members = entry.getValue();

            // Generar nombre base: si fusionados, crear nombre combinado
            String newName;
            if (members.size() == 1) {
                newName = members.get(0);
            } else {
                // Construir nombre fusionado (ej: Q2_F)
                newName = members.stream().collect(Collectors.joining("_")) + "_F";
                // Simplificar si ya tienen nombres cortos
                newName = "Q" + (nameCounter);
            }
            nameCounter++;
            classToNewName.put(entry.getKey(), newName);
            mergedStates.put(newName, members);
        }

        result.setMergedStates(mergedStates);

        // Construir función de renombramiento: estado original → nuevo nombre
        Map<String, String> renameMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            renameMap.put(states.get(i), classToNewName.get(root));
        }
        renameMap.put(TRAP, TRAP); // estado trampa permanece

        // Construir transiciones del AFD minimizado
        List<String> newStates = new ArrayList<>(new LinkedHashSet<>(classToNewName.values()));
        Map<String, Map<String, String>> newTransitions = new LinkedHashMap<>();
        List<String> newAccepting = new ArrayList<>();

        Set<String> processed = new HashSet<>();
        for (Map.Entry<Integer, List<String>> entry : classes.entrySet()) {
            String newName = classToNewName.get(entry.getKey());
            if (processed.contains(newName)) continue;
            processed.add(newName);

            // Usar el primer estado representante para obtener transiciones
            String representative = entry.getValue().get(0);

            Map<String, String> rowTransitions = new LinkedHashMap<>();
            for (String symbol : alphabet) {
                String dest = transition(afd, representative, symbol);
                if (dest == null || dest.equals(TRAP)) {
                    rowTransitions.put(symbol, TRAP);
                } else {
                    rowTransitions.put(symbol, renameMap.getOrDefault(dest, dest));
                }
            }
            newTransitions.put(newName, rowTransitions);

            // Verificar si es estado de aceptación
            boolean isFinal = entry.getValue().stream().anyMatch(accepting::contains);
            if (isFinal) newAccepting.add(newName);
        }

        // Construir stateMapping para el minimizado
        Map<String, List<String>> newStateMapping = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : mergedStates.entrySet()) {
            // Mapear a subconjuntos del AFND original si están disponibles
            List<String> originalMapped = new ArrayList<>();
            for (String origState : entry.getValue()) {
                if (afd.getStateMapping() != null && afd.getStateMapping().containsKey(origState)) {
                    originalMapped.addAll(afd.getStateMapping().get(origState));
                } else {
                    originalMapped.add(origState);
                }
            }
            newStateMapping.put(entry.getKey(), originalMapped);
        }

        AFD minimized = new AFD();
        minimized.setName("AFD_Minimizado");
        minimized.setStates(newStates);
        minimized.setAlphabet(new ArrayList<>(alphabet));
        minimized.setTransitions(newTransitions);
        minimized.setInitialState(classToNewName.get(initialRoot));
        minimized.setAcceptingStates(newAccepting);
        minimized.setStateMapping(newStateMapping);

        result.setMinimizedAfd(minimized);
        return result;
    }

    // ─── Métodos auxiliares ───────────────────────────────────────────────────

    /**
     * Obtiene δ(state, symbol) del AFD.
     * Retorna TRAP si no existe transición o si el destino es ∅.
     */
    private String transition(AFD afd, String state, String symbol) {
        if (state == null || state.equals(TRAP)) return TRAP;
        String dest = afd.getTransition(state, symbol);
        return (dest == null || dest.equals(TRAP)) ? TRAP : dest;
    }

    /**
     * Determina si el par (dp, dq) está distinguido.
     * Reglas:
     *  - Si uno es TRAP y el otro es estado final → distinguidos.
     *  - Si ambos son TRAP → no distinguidos.
     *  - Si ambos son el mismo estado → no distinguidos.
     *  - De lo contrario, buscar en la tabla.
     */
    private boolean areDistinguished(String dp, String dq, List<String> states,
                                     boolean[][] distinguished, List<String> accepting) {
        if (dp.equals(dq)) return false;

        boolean dpTrap = dp.equals(TRAP);
        boolean dqTrap = dq.equals(TRAP);

        if (dpTrap && dqTrap) return false;

        // Un estado trampa se trata como estado no-final
        if (dpTrap) {
            // (∅, dq): distinguido si dq es final
            return accepting.contains(dq);
        }
        if (dqTrap) {
            // (dp, ∅): distinguido si dp es final
            return accepting.contains(dp);
        }

        int idxP = states.indexOf(dp);
        int idxQ = states.indexOf(dq);

        if (idxP < 0 || idxQ < 0) return false; // estado desconocido

        int lo = Math.min(idxP, idxQ);
        int hi = Math.max(idxP, idxQ);
        return distinguished[lo][hi];
    }

    /** Union-Find: encuentra el representante de la clase de i */
    private int find(int[] parent, int i) {
        if (parent[i] != i) parent[i] = find(parent, parent[i]);
        return parent[i];
    }

    /** Union-Find: une las clases de i y j */
    private void union(int[] parent, int i, int j) {
        int ri = find(parent, i);
        int rj = find(parent, j);
        if (ri != rj) parent[ri] = rj;
    }
}
