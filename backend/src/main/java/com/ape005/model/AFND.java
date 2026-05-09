package com.ape005.model;

import java.util.*;

/**
 * Representa un Autómata Finito No Determinista (AFND).
 * Quíntupla: (Q, Σ, δ, q0, F)
 *   Q  = conjunto de estados
 *   Σ  = alfabeto
 *   δ  = función de transición: Q × Σ → P(Q)  (devuelve un conjunto de estados)
 *   q0 = estado inicial
 *   F  = conjunto de estados de aceptación
 */
public class AFND {

    /** Conjunto de estados */
    private List<String> states;

    /** Alfabeto (símbolos de entrada) */
    private List<String> alphabet;

    /**
     * Función de transición δ(estado, símbolo) → {estados destino}.
     * Representada como Map<estado, Map<símbolo, List<estados_destino>>>
     */
    private Map<String, Map<String, List<String>>> transitions;

    /** Estado inicial */
    private String initialState;

    /** Conjunto de estados de aceptación */
    private List<String> acceptingStates;

    // ─── Constructores ────────────────────────────────────────────────────────

    public AFND() {
        this.transitions = new LinkedHashMap<>();
    }

    public AFND(List<String> states,
                List<String> alphabet,
                Map<String, Map<String, List<String>>> transitions,
                String initialState,
                List<String> acceptingStates) {
        this.states = states;
        this.alphabet = alphabet;
        this.transitions = transitions;
        this.initialState = initialState;
        this.acceptingStates = acceptingStates;
    }

    // ─── Método auxiliar ──────────────────────────────────────────────────────

    /**
     * Obtiene los estados destino para δ(estado, símbolo).
     * Devuelve lista vacía si no existe la transición.
     */
    public List<String> getTransition(String state, String symbol) {
        return transitions
                .getOrDefault(state, Collections.emptyMap())
                .getOrDefault(symbol, Collections.emptyList());
    }

    // ─── Getters y Setters ────────────────────────────────────────────────────

    public List<String> getStates() { return states; }
    public void setStates(List<String> states) { this.states = states; }

    public List<String> getAlphabet() { return alphabet; }
    public void setAlphabet(List<String> alphabet) { this.alphabet = alphabet; }

    public Map<String, Map<String, List<String>>> getTransitions() { return transitions; }
    public void setTransitions(Map<String, Map<String, List<String>>> transitions) {
        this.transitions = transitions;
    }

    public String getInitialState() { return initialState; }
    public void setInitialState(String initialState) { this.initialState = initialState; }

    public List<String> getAcceptingStates() { return acceptingStates; }
    public void setAcceptingStates(List<String> acceptingStates) {
        this.acceptingStates = acceptingStates;
    }
}
