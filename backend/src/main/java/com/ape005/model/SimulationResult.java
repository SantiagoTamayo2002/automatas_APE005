package com.ape005.model;

import java.util.*;

/**
 * Resultado de simular una cadena sobre un autómata.
 */
public class SimulationResult {

    /** Cadena evaluada */
    private String input;

    /** Si la cadena es aceptada */
    private boolean accepted;

    /** Tipo de autómata ("AFND", "AFD", "AFD_MIN") */
    private String automataType;

    /** Secuencia de pasos de la simulación */
    private List<SimulationStep> path;

    /** Estado final alcanzado */
    private String finalState;

    /** Descripción del resultado */
    private String description;

    public SimulationResult() { this.path = new ArrayList<>(); }

    // ─── Clase interna ────────────────────────────────────────────────────────

    public static class SimulationStep {
        private String currentState;  // estado(s) actual(es)
        private String symbol;        // símbolo leído
        private String nextState;     // estado(s) siguiente(s)

        public SimulationStep(String current, String symbol, String next) {
            this.currentState = current;
            this.symbol = symbol;
            this.nextState = next;
        }

        public String getCurrentState() { return currentState; }
        public String getSymbol() { return symbol; }
        public String getNextState() { return nextState; }
    }

    // ─── Getters / Setters ────────────────────────────────────────────────────

    public String getInput() { return input; }
    public void setInput(String i) { this.input = i; }
    public boolean isAccepted() { return accepted; }
    public void setAccepted(boolean a) { this.accepted = a; }
    public String getAutomataType() { return automataType; }
    public void setAutomataType(String t) { this.automataType = t; }
    public List<SimulationStep> getPath() { return path; }
    public void setPath(List<SimulationStep> p) { this.path = p; }
    public String getFinalState() { return finalState; }
    public void setFinalState(String f) { this.finalState = f; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
}
