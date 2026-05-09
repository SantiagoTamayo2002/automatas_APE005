package com.ape005.model;

import java.util.*;

/**
 * Resultado del algoritmo de minimización por tabla de equivalencia de pares.
 */
public class MinimizationResult {

    /** AFD minimizado resultante */
    private AFD minimizedAfd;

    /** Tabla de pares con resultado final de cada par */
    private List<PairEntry> pairTable;

    /** Iteraciones del algoritmo */
    private List<IterationStep> iterations;

    /** Estados fusionados: clave = nombre nuevo, valor = lista de estados fusionados */
    private Map<String, List<String>> mergedStates;

    /** Mensaje si ya era mínimo */
    private String message;

    public MinimizationResult() {
        this.pairTable = new ArrayList<>();
        this.iterations = new ArrayList<>();
        this.mergedStates = new LinkedHashMap<>();
    }

    // ─── Clases internas ─────────────────────────────────────────────────────

    /** Entrada de la tabla de pares */
    public static class PairEntry {
        private String stateA;
        private String stateB;
        private boolean distinguished;  // true = X (distinguibles), false = equivalentes
        private String reason;          // razón de la distinción o equivalencia
        private int markedInIteration;  // iteración en que fue marcado (-1 = iter. 0, -2 = no marcado)

        public String getStateA() { return stateA; }
        public void setStateA(String s) { this.stateA = s; }
        public String getStateB() { return stateB; }
        public void setStateB(String s) { this.stateB = s; }
        public boolean isDistinguished() { return distinguished; }
        public void setDistinguished(boolean d) { this.distinguished = d; }
        public String getReason() { return reason; }
        public void setReason(String r) { this.reason = r; }
        public int getMarkedInIteration() { return markedInIteration; }
        public void setMarkedInIteration(int i) { this.markedInIteration = i; }
    }

    /** Un paso de iteración del algoritmo */
    public static class IterationStep {
        private int iteration;
        private List<String> newlyMarked;  // pares marcados en esta iteración
        private String description;

        public IterationStep() { this.newlyMarked = new ArrayList<>(); }

        public int getIteration() { return iteration; }
        public void setIteration(int i) { this.iteration = i; }
        public List<String> getNewlyMarked() { return newlyMarked; }
        public void setNewlyMarked(List<String> n) { this.newlyMarked = n; }
        public String getDescription() { return description; }
        public void setDescription(String d) { this.description = d; }
    }

    // ─── Getters / Setters ────────────────────────────────────────────────────

    public AFD getMinimizedAfd() { return minimizedAfd; }
    public void setMinimizedAfd(AFD a) { this.minimizedAfd = a; }
    public List<PairEntry> getPairTable() { return pairTable; }
    public void setPairTable(List<PairEntry> p) { this.pairTable = p; }
    public List<IterationStep> getIterations() { return iterations; }
    public void setIterations(List<IterationStep> i) { this.iterations = i; }
    public Map<String, List<String>> getMergedStates() { return mergedStates; }
    public void setMergedStates(Map<String, List<String>> m) { this.mergedStates = m; }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m; }
}
