package com.ape005.algorithm;

import com.ape005.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Algoritmo de simulación de cadenas sobre AFND y AFD.
 *
 * Para el AFND se usa simulación por conjuntos de estados activos (subset simulation):
 *   - Se mantiene el conjunto de estados activos en cada paso.
 *   - La cadena es aceptada si algún estado activo al final es de aceptación.
 *
 * Para el AFD la simulación es determinista:
 *   - Se sigue un único estado a la vez.
 *   - La cadena es aceptada si el estado final es de aceptación.
 */
public class SimulationAlgorithm {

    /**
     * Simula una cadena sobre un AFND.
     *
     * @param nfa     El AFND
     * @param input   Los símbolos de la cadena como lista (ya parseados)
     * @param rawInput La cadena original para mostrar
     */
    public SimulationResult simulateNFA(AFND nfa, List<String> input, String rawInput) {
        SimulationResult result = new SimulationResult();
        result.setAutomataType("AFND");
        result.setInput(rawInput);

        // Estado inicial: conjunto {q0}
        Set<String> currentStates = new LinkedHashSet<>();
        currentStates.add(nfa.getInitialState());

        List<SimulationResult.SimulationStep> path = new ArrayList<>();

        for (String symbol : input) {
            Set<String> nextStates = new LinkedHashSet<>();
            for (String state : currentStates) {
                List<String> targets = nfa.getTransition(state, symbol);
                nextStates.addAll(targets);
            }

            String from = "{" + String.join(",", currentStates) + "}";
            String to = nextStates.isEmpty() ? "∅" : "{" + String.join(",", nextStates) + "}";
            path.add(new SimulationResult.SimulationStep(from, symbol, to));

            currentStates = nextStates;
        }

        result.setPath(path);

        // Verificar aceptación
        List<String> accepting = nfa.getAcceptingStates();
        boolean accepted = currentStates.stream().anyMatch(accepting::contains);
        result.setAccepted(accepted);

        String finalStr = currentStates.isEmpty() ? "∅" : "{" + String.join(",", currentStates) + "}";
        result.setFinalState(finalStr);
        result.setDescription(accepted
                ? "ACEPTADA: El conjunto final " + finalStr + " contiene estado(s) de aceptación."
                : "RECHAZADA: El conjunto final " + finalStr + " no contiene estados de aceptación.");

        return result;
    }

    /**
     * Simula una cadena sobre un AFD.
     *
     * @param afd       El AFD
     * @param input     Los símbolos como lista
     * @param rawInput  La cadena original
     * @param typeName  Nombre para identificar el autómata ("AFD" o "AFD_MIN")
     */
    public SimulationResult simulateDFA(AFD afd, List<String> input, String rawInput, String typeName) {
        SimulationResult result = new SimulationResult();
        result.setAutomataType(typeName);
        result.setInput(rawInput);

        String current = afd.getInitialState();
        List<SimulationResult.SimulationStep> path = new ArrayList<>();
        boolean trapped = false;

        for (String symbol : input) {
            if (trapped) {
                path.add(new SimulationResult.SimulationStep("∅", symbol, "∅"));
                continue;
            }

            String next = afd.getTransition(current, symbol);
            if (next == null || next.equals("∅")) {
                path.add(new SimulationResult.SimulationStep(current, symbol, "∅"));
                trapped = true;
                current = "∅";
            } else {
                path.add(new SimulationResult.SimulationStep(current, symbol, next));
                current = next;
            }
        }

        result.setPath(path);
        result.setFinalState(current);

        boolean accepted = !trapped && afd.isAccepting(current);
        result.setAccepted(accepted);
        result.setDescription(accepted
                ? "ACEPTADA: El estado final '" + current + "' es de aceptación."
                : "RECHAZADA: El estado final '" + current + "' no es de aceptación" + (trapped ? " (estado trampa)." : "."));

        return result;
    }

    /**
     * Parsea una cadena de texto en símbolos del alfabeto.
     * Si los símbolos contienen más de un carácter (ej. "HDR", "TEMP"),
     * se deben separar por espacios o comas; si son de un solo carácter, se separan por carácter.
     *
     * @param input    Cadena de entrada del usuario
     * @param alphabet Alfabeto del autómata para determinar si son multi-char
     */
    public List<String> parseInput(String input, List<String> alphabet) {
        if (input == null || input.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // Si el alfabeto tiene símbolos multi-carácter, separar por espacio o coma
        boolean multiChar = alphabet.stream().anyMatch(s -> s.length() > 1);

        if (multiChar) {
            // Separar por espacio, coma, punto y coma
            String[] parts = input.trim().split("[\\s,;]+");
            return Arrays.stream(parts)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } else {
            // Separar carácter por carácter (ignorar separadores)
            return input.chars()
                    .mapToObj(c -> String.valueOf((char) c))
                    .filter(c -> !c.isBlank())
                    .collect(Collectors.toList());
        }
    }
}
