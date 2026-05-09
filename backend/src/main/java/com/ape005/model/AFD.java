package com.ape005.model;

import java.util.*;

/**
 * Representa un Autómata Finito Determinista (AFD).
 * Quíntupla: (Q, Σ, δ, q0, F)
 *   δ : Q × Σ → Q  (función total; puede apuntar a estado trampa "∅")
 */
public class AFD {

    /** Nombre identificador del autómata (ej. "AFD_Subconjuntos", "AFD_Minimizado") */
    private String name;

    /** Conjunto de estados */
    private List<String> states;

    /** Alfabeto */
    private List<String> alphabet;

    /**
     * Función de transición determinista δ(estado, símbolo) → estado.
     * Map<estado, Map<símbolo, estado_destino>>
     * El valor null o "∅" indica estado trampa (no existe transición).
     */
    private Map<String, Map<String, String>> transitions;

    /** Estado inicial */
    private String initialState;

    /** Conjunto de estados de aceptación */
    private List<String> acceptingStates;

    /**
     * Mapeo de cada estado del AFD al subconjunto de estados del AFND que representa.
     * Útil para el resultado de subconjuntos.
     */
    private Map<String, List<String>> stateMapping;

    // ─── Constructores ────────────────────────────────────────────────────────

    public AFD() {
        this.transitions = new LinkedHashMap<>();
        this.stateMapping = new LinkedHashMap<>();
    }

    // ─── Método auxiliar ──────────────────────────────────────────────────────

    /**
     * Devuelve el estado destino para δ(estado, símbolo).
     * Retorna null si no existe transición (estado trampa).
     */
    public String getTransition(String state, String symbol) {
        return transitions
                .getOrDefault(state, Collections.emptyMap())
                .getOrDefault(symbol, null);
    }

    /** Verifica si un estado es de aceptación */
    public boolean isAccepting(String state) {
        return acceptingStates != null && acceptingStates.contains(state);
    }

    // ─── Getters y Setters ────────────────────────────────────────────────────

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getStates() { return states; }
    public void setStates(List<String> states) { this.states = states; }

    public List<String> getAlphabet() { return alphabet; }
    public void setAlphabet(List<String> alphabet) { this.alphabet = alphabet; }

    public Map<String, Map<String, String>> getTransitions() { return transitions; }
    public void setTransitions(Map<String, Map<String, String>> transitions) {
        this.transitions = transitions;
    }

    public String getInitialState() { return initialState; }
    public void setInitialState(String initialState) { this.initialState = initialState; }

    public List<String> getAcceptingStates() { return acceptingStates; }
    public void setAcceptingStates(List<String> acceptingStates) {
        this.acceptingStates = acceptingStates;
    }

    public Map<String, List<String>> getStateMapping() { return stateMapping; }
    public void setStateMapping(Map<String, List<String>> stateMapping) {
        this.stateMapping = stateMapping;
    }
}
