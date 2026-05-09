package com.ape005.service;

import com.ape005.algorithm.*;
import com.ape005.dto.*;
import com.ape005.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Servicio principal que orquesta todos los algoritmos de autómatas.
 * Responsabilidades:
 *  - Mantener el estado de los autómatas en memoria para la sesión.
 *  - Coordinar AFND → AFD (subconjuntos) → AFD minimizado.
 *  - Exponer simulación y verificación experimental.
 */
@Service
public class AutomataService {

    private final SubsetConstructionAlgorithm subsetAlgorithm = new SubsetConstructionAlgorithm();
    private final MinimizationAlgorithm minimizationAlgorithm = new MinimizationAlgorithm();
    private final SimulationAlgorithm simulationAlgorithm = new SimulationAlgorithm();

    // ─── Estado en memoria (simplificado para uso académico) ──────────────────
    // En producción se usaría una BD o sesión; aquí usamos un mapa por ID.
    private final Map<String, AutomataSession> sessions = new LinkedHashMap<>();

    // ─── Autómatas precargados (de la práctica APE 005) ──────────────────────

    /**
     * Retorna los tres autómatas precargados de la práctica.
     */
    public List<PreconfiguredAutomataDTO> getPreconfigured() {
        List<PreconfiguredAutomataDTO> list = new ArrayList<>();

        // ── 1. Bioinformática: Reconocimiento de secuencias genéticas ──────────
        list.add(new PreconfiguredAutomataDTO(
                "bioinformatica",
                "Reconocimiento de Secuencias Genéticas (Bioinformática)",
                "Reconoce el patrón K G X* F en cadenas sobre el alfabeto {K, G, X, F}",
                buildBioinfNFA(),
                true  // tiene minimización
        ));

        // ── 2. IoT: Validación de Protocolo de Telemetría ─────────────────────
        list.add(new PreconfiguredAutomataDTO(
                "iot",
                "Validación de Protocolo de Telemetría IoT",
                "Reconoce HDR (TEMP|HUM)* CRC sobre el alfabeto {HDR, TEMP, HUM, CRC}",
                buildIoTNFA(),
                true  // tiene minimización
        ));

        // ── 3. Comportamiento de Usuario ──────────────────────────────────────
        list.add(new PreconfiguredAutomataDTO(
                "usuario",
                "Analizador de Comportamiento de Usuario",
                "Reconoce HOME SEARCH+ CART sobre el alfabeto {HOME, SEARCH, CART}",
                buildUsuarioNFA(),
                false // AFD subconjuntos ya es mínimo (nota del práctica)
        ));

        return list;
    }

    // ─── AFND → AFD ───────────────────────────────────────────────────────────

    /**
     * Convierte un AFND en AFD mediante construcción de subconjuntos.
     */
    public SubsetConstructionResult convertToAFD(AFND nfa) {
        return subsetAlgorithm.convert(nfa);
    }

    // ─── AFD → AFD Mínimo ─────────────────────────────────────────────────────

    /**
     * Minimiza un AFD usando tabla de equivalencia de pares.
     */
    public MinimizationResult minimizeAFD(AFD afd) {
        return minimizationAlgorithm.minimize(afd);
    }

    // ─── Simulación de cadenas ────────────────────────────────────────────────

    /**
     * Simula una cadena sobre los tres autómatas y retorna los tres resultados.
     */
    public TripleSimulationResult simulateAll(AFND nfa, AFD afd, AFD minAfd,
                                              String input) {
        List<String> parsed = simulationAlgorithm.parseInput(input, nfa.getAlphabet());

        SimulationResult rNfa  = simulationAlgorithm.simulateNFA(nfa, parsed, input);
        SimulationResult rAfd  = simulationAlgorithm.simulateDFA(afd, parsed, input, "AFD");
        SimulationResult rMin  = simulationAlgorithm.simulateDFA(minAfd, parsed, input, "AFD_MIN");

        return new TripleSimulationResult(rNfa, rAfd, rMin);
    }

    /**
     * Simula una cadena sobre solo el AFND.
     */
    public SimulationResult simulateNFA(AFND nfa, String input) {
        List<String> parsed = simulationAlgorithm.parseInput(input, nfa.getAlphabet());
        return simulationAlgorithm.simulateNFA(nfa, parsed, input);
    }

    /**
     * Simula una cadena sobre solo un AFD.
     */
    public SimulationResult simulateDFA(AFD afd, String input, String type) {
        List<String> parsed = simulationAlgorithm.parseInput(input, afd.getAlphabet());
        return simulationAlgorithm.simulateDFA(afd, parsed, input, type);
    }

    // ─── Verificación experimental ────────────────────────────────────────────

    /**
     * Genera y corre automáticamente una suite de 20+ cadenas de prueba.
     * Compara los resultados entre los tres autómatas.
     */
    public ExperimentalVerificationResult runExperimentalVerification(
            AFND nfa, AFD afd, AFD minAfd, List<String> testStrings) {

        ExperimentalVerificationResult result = new ExperimentalVerificationResult();
        List<ExperimentalVerificationResult.TestRow> rows = new ArrayList<>();
        int allEqual = 0;

        for (String input : testStrings) {
            List<String> parsed = simulationAlgorithm.parseInput(input, nfa.getAlphabet());

            SimulationResult rNfa = simulationAlgorithm.simulateNFA(nfa, parsed, input);
            SimulationResult rAfd = simulationAlgorithm.simulateDFA(afd, parsed, input, "AFD");
            SimulationResult rMin = simulationAlgorithm.simulateDFA(minAfd, parsed, input, "AFD_MIN");

            ExperimentalVerificationResult.TestRow row = new ExperimentalVerificationResult.TestRow();
            row.setInput(input);
            row.setNfaResult(rNfa.isAccepted() ? "Accept" : "Reject");
            row.setAfdResult(rAfd.isAccepted() ? "Accept" : "Reject");
            row.setMinResult(rMin.isAccepted() ? "Accept" : "Reject");

            boolean consistent = (rNfa.isAccepted() == rAfd.isAccepted()) &&
                                 (rAfd.isAccepted() == rMin.isAccepted());
            row.setConsistent(consistent);
            if (consistent) allEqual++;

            rows.add(row);
        }

        result.setRows(rows);
        result.setTotalTests(testStrings.size());
        result.setConsistentTests(allEqual);
        result.setEquivalenceVerified(allEqual == testStrings.size());

        return result;
    }

    // ─── Constructores de autómatas de la práctica ───────────────────────────

    /** AFND de Bioinformática: reconoce K G X* F */
    private AFND buildBioinfNFA() {
        AFND nfa = new AFND();
        nfa.setStates(Arrays.asList("q0","q1","q2","q3","q4"));
        nfa.setAlphabet(Arrays.asList("K","G","X","F"));
        nfa.setInitialState("q0");
        nfa.setAcceptingStates(Collections.singletonList("q4"));

        Map<String,Map<String,List<String>>> t = new LinkedHashMap<>();
        t.put("q0", map("K",list("q0","q1"), "G",list("q0"), "X",list("q0"), "F",list("q0")));
        t.put("q1", map("G",list("q2")));
        t.put("q2", map("X",list("q3"), "F",list("q4")));
        t.put("q3", map("X",list("q3"), "F",list("q4")));
        t.put("q4", map());
        nfa.setTransitions(t);
        return nfa;
    }

    /** AFND de IoT: reconoce HDR (TEMP|HUM)* CRC */
    private AFND buildIoTNFA() {
        AFND nfa = new AFND();
        nfa.setStates(Arrays.asList("q0","q1","q2","q3"));
        nfa.setAlphabet(Arrays.asList("HDR","TEMP","HUM","CRC"));
        nfa.setInitialState("q0");
        nfa.setAcceptingStates(Collections.singletonList("q3"));

        Map<String,Map<String,List<String>>> t = new LinkedHashMap<>();
        t.put("q0", map("HDR",list("q1")));
        t.put("q1", map("TEMP",list("q2","q1"), "HUM",list("q2","q1"), "CRC",list("q3")));
        t.put("q2", map("CRC",list("q3")));
        t.put("q3", map());
        nfa.setTransitions(t);
        return nfa;
    }

    /** AFND de Comportamiento de Usuario: reconoce HOME SEARCH+ CART */
    private AFND buildUsuarioNFA() {
        AFND nfa = new AFND();
        nfa.setStates(Arrays.asList("q0","q1","q2","q3"));
        nfa.setAlphabet(Arrays.asList("HOME","SEARCH","CART"));
        nfa.setInitialState("q0");
        nfa.setAcceptingStates(Collections.singletonList("q3"));

        Map<String,Map<String,List<String>>> t = new LinkedHashMap<>();
        t.put("q0", map("HOME",list("q1")));
        t.put("q1", map("SEARCH",list("q1","q2")));
        t.put("q2", map("CART",list("q3")));
        t.put("q3", map());
        nfa.setTransitions(t);
        return nfa;
    }

    // ─── Cadenas de prueba por autómata ──────────────────────────────────────

    public List<String> getBioinfTestStrings() {
        return Arrays.asList(
            "KGXF", "KKKGF", "FGXK", "XXXKKK", "FXFXK",
            "KGF", "KXGXGX", "FKXKXF", "KGXXXXG", "FFFFF",
            "KXFG", "FXK", "KKKGGGFFXX", "KGFX", "XGGKK",
            "KFKXKGXF", "GFKXKFG", "GGGGG", "GKFFFKG", "KGXXXF"
        );
    }

    public List<String> getIoTTestStrings() {
        return Arrays.asList(
            "HDR CRC", "HDR TEMP CRC", "HDR HUM CRC",
            "HDR TEMP TEMP CRC", "HDR HUM HUM CRC",
            "HDR TEMP HUM CRC", "HDR HUM TEMP CRC",
            "HDR TEMP TEMP TEMP CRC", "HDR HUM TEMP HUM CRC",
            "HDR TEMP TEMP TEMP TEMP CRC",
            "CRC", "HDR", "HDR TEMP", "TEMP CRC",
            "HDR CRC CRC", "HDR HDR CRC", "HDR CRC TEMP",
            "HDR TEMP HDR CRC", "CRC HDR", "TEMP"
        );
    }

    public List<String> getUsuarioTestStrings() {
        return Arrays.asList(
            "HOME SEARCH CART", "HOME SEARCH SEARCH CART",
            "HOME SEARCH SEARCH SEARCH CART",
            "HOME SEARCH SEARCH SEARCH SEARCH CART",
            "HOME SEARCH SEARCH SEARCH SEARCH SEARCH CART",
            "HOME SEARCH SEARCH SEARCH SEARCH SEARCH SEARCH CART",
            "HOME SEARCH SEARCH SEARCH SEARCH SEARCH SEARCH SEARCH CART",
            "HOME CART", "SEARCH CART", "HOME SEARCH",
            "HOME", "CART",
            "HOME HOME SEARCH CART", "HOME SEARCH CART SEARCH",
            "SEARCH HOME SEARCH CART", "HOME SEARCH CART CART",
            "HOME SEARCH HOME CART", "HOME SEARCH CART HOME CART",
            "HOME SEARCH SEARCH HOME SEARCH CART", "HOME SEARCH SEARCH CART HOME SEARCH CART"
        );
    }

    // ─── Utilidades privadas ──────────────────────────────────────────────────

    @SafeVarargs
    private <K,V> Map<K,V> map(Object... pairs) {
        Map<K,V> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length - 1; i += 2) {
            //noinspection unchecked
            m.put((K) pairs[i], (V) pairs[i+1]);
        }
        return m;
    }

    private List<String> list(String... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    private Map<String,List<String>> map() {
        return new LinkedHashMap<>();
    }

    // ─── Clase de sesión interna ──────────────────────────────────────────────
    public static class AutomataSession {
        public AFND nfa;
        public AFD afd;
        public AFD minAfd;
    }
}
