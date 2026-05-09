package com.ape005.model;

import java.util.*;

/**
 * Resultado del algoritmo de construcción de subconjuntos.
 * Incluye el AFD resultante y los pasos intermedios del algoritmo para visualización.
 */
public class SubsetConstructionResult {

    /** AFD obtenido */
    private AFD afd;

    /**
     * Pasos del algoritmo: cada paso documenta qué subconjunto se procesó
     * y qué nuevos subconjuntos se descubrieron.
     */
    private List<SubsetStep> steps;

    /** Tabla completa de subconjuntos (antes del renombramiento) */
    private List<SubsetTableRow> subsetTable;

    public SubsetConstructionResult() {
        this.steps = new ArrayList<>();
        this.subsetTable = new ArrayList<>();
    }

    // ─── Clases internas ─────────────────────────────────────────────────────

    /** Un paso del algoritmo de subconjuntos */
    public static class SubsetStep {
        private int stepNumber;
        private String subsetName;          // nombre asignado, ej. "Q2"
        private List<String> subsetStates;  // estados AFND en este subconjunto
        private Map<String, List<String>> transitions; // símbolo → estados alcanzables
        private Map<String, String> namedTransitions;  // símbolo → nombre del subconjunto destino
        private boolean isNew;              // si este subconjunto era nuevo al descubrirlo

        public SubsetStep() { this.transitions = new LinkedHashMap<>(); this.namedTransitions = new LinkedHashMap<>(); }

        public int getStepNumber() { return stepNumber; }
        public void setStepNumber(int n) { this.stepNumber = n; }
        public String getSubsetName() { return subsetName; }
        public void setSubsetName(String n) { this.subsetName = n; }
        public List<String> getSubsetStates() { return subsetStates; }
        public void setSubsetStates(List<String> s) { this.subsetStates = s; }
        public Map<String, List<String>> getTransitions() { return transitions; }
        public void setTransitions(Map<String, List<String>> t) { this.transitions = t; }
        public Map<String, String> getNamedTransitions() { return namedTransitions; }
        public void setNamedTransitions(Map<String, String> n) { this.namedTransitions = n; }
        public boolean isNew() { return isNew; }
        public void setNew(boolean n) { this.isNew = n; }
    }

    /** Fila de la tabla de subconjuntos */
    public static class SubsetTableRow {
        private String name;
        private List<String> states;
        private Map<String, String> transitions; // símbolo → nombre estado destino
        private boolean isFinal;

        public SubsetTableRow() { this.transitions = new LinkedHashMap<>(); }

        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public List<String> getStates() { return states; }
        public void setStates(List<String> s) { this.states = s; }
        public Map<String, String> getTransitions() { return transitions; }
        public void setTransitions(Map<String, String> t) { this.transitions = t; }
        public boolean isFinal() { return isFinal; }
        public void setFinal(boolean f) { this.isFinal = f; }
    }

    // ─── Getters / Setters ────────────────────────────────────────────────────

    public AFD getAfd() { return afd; }
    public void setAfd(AFD afd) { this.afd = afd; }
    public List<SubsetStep> getSteps() { return steps; }
    public void setSteps(List<SubsetStep> steps) { this.steps = steps; }
    public List<SubsetTableRow> getSubsetTable() { return subsetTable; }
    public void setSubsetTable(List<SubsetTableRow> t) { this.subsetTable = t; }
}
