package com.ape005.dto;

import com.ape005.model.*;
import java.util.*;

// ─── Request DTO ─────────────────────────────────────────────────────────────

/** DTO para recibir un AFND desde el frontend */
class AFNDRequest {
    private AFND nfa;
    public AFND getNfa() { return nfa; }
    public void setNfa(AFND nfa) { this.nfa = nfa; }
}

/** DTO para recibir un AFD (para minimización directa) */
class AFDRequest {
    private AFD afd;
    public AFD getAfd() { return afd; }
    public void setAfd(AFD afd) { this.afd = afd; }
}

/** DTO para simular una cadena */
class SimulationRequest {
    private String input;
    private AFND nfa;
    private AFD afd;
    private AFD minAfd;

    public String getInput() { return input; }
    public void setInput(String i) { this.input = i; }
    public AFND getNfa() { return nfa; }
    public void setNfa(AFND nfa) { this.nfa = nfa; }
    public AFD getAfd() { return afd; }
    public void setAfd(AFD afd) { this.afd = afd; }
    public AFD getMinAfd() { return minAfd; }
    public void setMinAfd(AFD a) { this.minAfd = a; }
}

/** DTO para verificación experimental */
class ExperimentalRequest {
    private AFND nfa;
    private AFD afd;
    private AFD minAfd;
    private List<String> testStrings;

    public AFND getNfa() { return nfa; }
    public void setNfa(AFND nfa) { this.nfa = nfa; }
    public AFD getAfd() { return afd; }
    public void setAfd(AFD afd) { this.afd = afd; }
    public AFD getMinAfd() { return minAfd; }
    public void setMinAfd(AFD a) { this.minAfd = a; }
    public List<String> getTestStrings() { return testStrings; }
    public void setTestStrings(List<String> t) { this.testStrings = t; }
}
