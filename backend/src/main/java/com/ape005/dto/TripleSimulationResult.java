package com.ape005.dto;

import com.ape005.model.SimulationResult;

/** Resultado de simular sobre los tres autómatas */
public class TripleSimulationResult {
    private SimulationResult nfaResult;
    private SimulationResult afdResult;
    private SimulationResult minResult;
    private boolean allEqual;

    public TripleSimulationResult(SimulationResult nfa, SimulationResult afd, SimulationResult min) {
        this.nfaResult = nfa;
        this.afdResult = afd;
        this.minResult = min;
        this.allEqual = (nfa.isAccepted() == afd.isAccepted()) && (afd.isAccepted() == min.isAccepted());
    }

    public SimulationResult getNfaResult() {
        return nfaResult;
    }

    public SimulationResult getAfdResult() {
        return afdResult;
    }

    public SimulationResult getMinResult() {
        return minResult;
    }

    public boolean isAllEqual() {
        return allEqual;
    }
}
