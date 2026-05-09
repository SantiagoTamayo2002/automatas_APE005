package com.ape005.dto;

import com.ape005.model.AFND;

/** Autómata precargado para el selector del frontend */
public class PreconfiguredAutomataDTO {
    private String id;
    private String name;
    private String description;
    private AFND nfa;
    private boolean supportsMinimization;

    public PreconfiguredAutomataDTO(String id, String name, String description,
            AFND nfa, boolean supportsMinimization) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.nfa = nfa;
        this.supportsMinimization = supportsMinimization;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public AFND getNfa() {
        return nfa;
    }

    public boolean isSupportsMinimization() {
        return supportsMinimization;
    }
}
