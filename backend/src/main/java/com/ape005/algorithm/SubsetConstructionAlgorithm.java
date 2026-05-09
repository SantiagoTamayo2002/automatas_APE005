package com.ape005.algorithm;

import com.ape005.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación manual del algoritmo de construcción de subconjuntos (Subset Construction).
 *
 * Algoritmo:
 *  1. El estado inicial del AFD es el conjunto {q0} del AFND.
 *  2. Para cada subconjunto S y cada símbolo a:
 *       δ_AFD(S, a) = ∪{ δ_AFND(q, a) | q ∈ S }
 *  3. Un subconjunto es de aceptación si contiene al menos un estado de aceptación del AFND.
 *  4. Se repite hasta no descubrir nuevos subconjuntos.
 *
 * Complejidad: O(2^n) en el peor caso (n = número de estados del AFND).
 */
public class SubsetConstructionAlgorithm {

    /**
     * Convierte un AFND en un AFD equivalente usando construcción de subconjuntos.
     *
     * @param nfa El AFND a convertir
     * @return SubsetConstructionResult con el AFD y los pasos del algoritmo
     */
    public SubsetConstructionResult convert(AFND nfa) {
        SubsetConstructionResult result = new SubsetConstructionResult();

        List<String> alphabet = nfa.getAlphabet();
        List<String> nfaAccepting = nfa.getAcceptingStates();

        // ── Mapa de subconjunto (ordenado) → nombre asignado ──────────────────
        // La clave es la representación canónica del subconjunto como lista ordenada
        Map<List<String>, String> subsetToName = new LinkedHashMap<>();

        // Cola de subconjuntos pendientes de procesar
        Queue<List<String>> pending = new LinkedList<>();

        // Contador para asignar nombres Q0, Q1, Q2, ...
        int counter = 0;

        // Estado inicial del AFD = {q0}
        List<String> initialSubset = Collections.singletonList(nfa.getInitialState());
        String initialName = "Q" + counter++;
        subsetToName.put(canonical(initialSubset), initialName);
        pending.add(initialSubset);

        // Estructuras del AFD resultante
        Map<String, Map<String, String>> afdTransitions = new LinkedHashMap<>();
        Map<String, List<String>> stateMapping = new LinkedHashMap<>();
        List<String> afdAccepting = new ArrayList<>();

        List<SubsetConstructionResult.SubsetStep> steps = new ArrayList<>();
        int stepNum = 0;

        // ── Bucle principal ───────────────────────────────────────────────────
        while (!pending.isEmpty()) {
            List<String> current = pending.poll();
            List<String> canonicalCurrent = canonical(current);
            String currentName = subsetToName.get(canonicalCurrent);

            stateMapping.put(currentName, new ArrayList<>(current));

            // Verificar si es estado de aceptación
            boolean isFinal = current.stream().anyMatch(nfaAccepting::contains);
            if (isFinal && !afdAccepting.contains(currentName)) {
                afdAccepting.add(currentName);
            }

            SubsetConstructionResult.SubsetStep step = new SubsetConstructionResult.SubsetStep();
            step.setStepNumber(stepNum++);
            step.setSubsetName(currentName);
            step.setSubsetStates(new ArrayList<>(current));
            step.setNew(true);

            Map<String, List<String>> rawTransitions = new LinkedHashMap<>();
            Map<String, String> namedTransitions = new LinkedHashMap<>();
            Map<String, String> afdRow = new LinkedHashMap<>();

            // Para cada símbolo del alfabeto
            for (String symbol : alphabet) {
                // Calcular la unión de transiciones de todos los estados del subconjunto
                Set<String> reachable = new LinkedHashSet<>();
                for (String state : current) {
                    List<String> targets = nfa.getTransition(state, symbol);
                    reachable.addAll(targets);
                }

                List<String> reachableList = new ArrayList<>(reachable);
                rawTransitions.put(symbol, reachableList);

                if (reachableList.isEmpty()) {
                    // Estado trampa ∅
                    namedTransitions.put(symbol, "∅");
                    afdRow.put(symbol, "∅");
                } else {
                    List<String> canonicalReachable = canonical(reachableList);
                    if (!subsetToName.containsKey(canonicalReachable)) {
                        // Nuevo subconjunto descubierto
                        String newName = "Q" + counter++;
                        subsetToName.put(canonicalReachable, newName);
                        pending.add(reachableList);
                    }
                    String targetName = subsetToName.get(canonicalReachable);
                    namedTransitions.put(symbol, targetName);
                    afdRow.put(symbol, targetName);
                }
            }

            step.setTransitions(rawTransitions);
            step.setNamedTransitions(namedTransitions);
            steps.add(step);

            afdTransitions.put(currentName, afdRow);
        }

        // ── Construir tabla de subconjuntos para visualización ─────────────────
        List<SubsetConstructionResult.SubsetTableRow> table = new ArrayList<>();
        for (Map.Entry<List<String>, String> entry : subsetToName.entrySet()) {
            SubsetConstructionResult.SubsetTableRow row = new SubsetConstructionResult.SubsetTableRow();
            row.setName(entry.getValue());
            row.setStates(entry.getKey());
            row.setFinal(afdAccepting.contains(entry.getValue()));
            row.setTransitions(afdTransitions.getOrDefault(entry.getValue(), Collections.emptyMap()));
            table.add(row);
        }

        // ── Construir AFD ─────────────────────────────────────────────────────
        AFD afd = new AFD();
        afd.setName("AFD_Subconjuntos");
        afd.setStates(new ArrayList<>(subsetToName.values()));
        afd.setAlphabet(new ArrayList<>(alphabet));
        afd.setTransitions(afdTransitions);
        afd.setInitialState(initialName);
        afd.setAcceptingStates(afdAccepting);
        afd.setStateMapping(stateMapping);

        result.setAfd(afd);
        result.setSteps(steps);
        result.setSubsetTable(table);

        return result;
    }

    /**
     * Devuelve una lista canónica (ordenada) de estados para usar como clave de mapa.
     */
    private List<String> canonical(List<String> states) {
        List<String> sorted = new ArrayList<>(states);
        Collections.sort(sorted);
        return sorted;
    }
}
