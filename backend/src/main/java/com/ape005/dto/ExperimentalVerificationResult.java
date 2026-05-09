package com.ape005.dto;

import java.util.ArrayList;
import java.util.List;

/** Resultado de la verificación experimental */
public class ExperimentalVerificationResult {
    private List<TestRow> rows;
    private int totalTests;
    private int consistentTests;
    private boolean equivalenceVerified;

    public ExperimentalVerificationResult() {
        rows = new ArrayList<>();
    }

    public static class TestRow {
        private String input;
        private String nfaResult;
        private String afdResult;
        private String minResult;
        private boolean consistent;

        public String getInput() {
            return input;
        }

        public void setInput(String i) {
            this.input = i;
        }

        public String getNfaResult() {
            return nfaResult;
        }

        public void setNfaResult(String r) {
            this.nfaResult = r;
        }

        public String getAfdResult() {
            return afdResult;
        }

        public void setAfdResult(String r) {
            this.afdResult = r;
        }

        public String getMinResult() {
            return minResult;
        }

        public void setMinResult(String r) {
            this.minResult = r;
        }

        public boolean isConsistent() {
            return consistent;
        }

        public void setConsistent(boolean c) {
            this.consistent = c;
        }
    }

    public List<TestRow> getRows() {
        return rows;
    }

    public void setRows(List<TestRow> r) {
        this.rows = r;
    }

    public int getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(int t) {
        this.totalTests = t;
    }

    public int getConsistentTests() {
        return consistentTests;
    }

    public void setConsistentTests(int c) {
        this.consistentTests = c;
    }

    public boolean isEquivalenceVerified() {
        return equivalenceVerified;
    }

    public void setEquivalenceVerified(boolean e) {
        this.equivalenceVerified = e;
    }
}
