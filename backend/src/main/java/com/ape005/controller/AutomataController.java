package com.ape005.controller;

import com.ape005.dto.*;
import com.ape005.model.*;
import com.ape005.service.AutomataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controlador REST principal para APE 005.
 * Expone todos los endpoints necesarios para el frontend React.
 *
 * Endpoints:
 *   GET  /api/automata/preconfigured         → Autómatas predefinidos de la práctica
 *   POST /api/automata/convert               → AFND → AFD (subconjuntos)
 *   POST /api/automata/minimize              → AFD → AFD minimizado
 *   POST /api/automata/simulate/nfa          → Simular cadena en AFND
 *   POST /api/automata/simulate/afd          → Simular cadena en AFD
 *   POST /api/automata/simulate/all          → Simular en los tres autómatas
 *   POST /api/automata/verify                → Verificación experimental
 *   GET  /api/automata/test-strings/{id}     → Cadenas de prueba para un autómata
 */
@RestController
@RequestMapping("/api/automata")
@CrossOrigin(origins = "http://localhost:3000")
public class AutomataController {

    private final AutomataService service;

    public AutomataController(AutomataService service) {
        this.service = service;
    }

    // ─── GET: Autómatas precargados ───────────────────────────────────────────

    @GetMapping("/preconfigured")
    public ResponseEntity<List<PreconfiguredAutomataDTO>> getPreconfigured() {
        return ResponseEntity.ok(service.getPreconfigured());
    }

    // ─── POST: Conversión AFND → AFD ─────────────────────────────────────────

    @PostMapping("/convert")
    public ResponseEntity<SubsetConstructionResult> convert(@RequestBody AFND nfa) {
        SubsetConstructionResult result = service.convertToAFD(nfa);
        return ResponseEntity.ok(result);
    }

    // ─── POST: Minimización AFD ───────────────────────────────────────────────

    @PostMapping("/minimize")
    public ResponseEntity<MinimizationResult> minimize(@RequestBody AFD afd) {
        MinimizationResult result = service.minimizeAFD(afd);
        return ResponseEntity.ok(result);
    }

    // ─── POST: Simulación AFND ────────────────────────────────────────────────

    @PostMapping("/simulate/nfa")
    public ResponseEntity<SimulationResult> simulateNFA(@RequestBody Map<String, Object> body) {
        AFND nfa = parseNFA(body);
        String input = (String) body.get("input");
        return ResponseEntity.ok(service.simulateNFA(nfa, input));
    }

    // ─── POST: Simulación AFD ─────────────────────────────────────────────────

    @PostMapping("/simulate/afd")
    public ResponseEntity<SimulationResult> simulateAFD(@RequestBody Map<String, Object> body) {
        AFD afd = parseAFD(body, "afd");
        String input = (String) body.get("input");
        String type  = (String) body.getOrDefault("type", "AFD");
        return ResponseEntity.ok(service.simulateDFA(afd, input, type));
    }

    // ─── POST: Simulación en los tres autómatas ───────────────────────────────

    @PostMapping("/simulate/all")
    public ResponseEntity<TripleSimulationResult> simulateAll(@RequestBody SimulationAllRequest req) {
        TripleSimulationResult result = service.simulateAll(
                req.getNfa(), req.getAfd(), req.getMinAfd(), req.getInput());
        return ResponseEntity.ok(result);
    }

    // ─── POST: Verificación experimental ─────────────────────────────────────

    @PostMapping("/verify")
    public ResponseEntity<ExperimentalVerificationResult> verify(
            @RequestBody VerificationRequest req) {
        ExperimentalVerificationResult result = service.runExperimentalVerification(
                req.getNfa(), req.getAfd(), req.getMinAfd(), req.getTestStrings());
        return ResponseEntity.ok(result);
    }

    // ─── GET: Cadenas de prueba ───────────────────────────────────────────────

    @GetMapping("/test-strings/{id}")
    public ResponseEntity<List<String>> getTestStrings(@PathVariable String id) {
        List<String> strings = switch (id) {
            case "bioinformatica" -> service.getBioinfTestStrings();
            case "iot"           -> service.getIoTTestStrings();
            case "usuario"       -> service.getUsuarioTestStrings();
            default              -> Collections.emptyList();
        };
        return ResponseEntity.ok(strings);
    }

    // ─── GET: Health check ────────────────────────────────────────────────────

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "app", "APE005 - Automata Backend",
                "version", "1.0.0"
        ));
    }

    // ─── Parsers auxiliares (para compatibilidad con Map<String,Object>) ──────

    @SuppressWarnings("unchecked")
    private AFND parseNFA(Map<String, Object> body) {
        Object nfaObj = body.get("nfa");
        // En producción usar ObjectMapper; aquí lanzamos si no viene bien tipado
        if (nfaObj instanceof AFND) return (AFND) nfaObj;
        throw new IllegalArgumentException("Campo 'nfa' requerido");
    }

    @SuppressWarnings("unchecked")
    private AFD parseAFD(Map<String, Object> body, String key) {
        Object afdObj = body.get(key);
        if (afdObj instanceof AFD) return (AFD) afdObj;
        throw new IllegalArgumentException("Campo '" + key + "' requerido");
    }

    // ─── Clases internas de request ───────────────────────────────────────────

    public static class SimulationAllRequest {
        private AFND nfa;
        private AFD afd;
        private AFD minAfd;
        private String input;

        public AFND getNfa() { return nfa; }
        public void setNfa(AFND n) { this.nfa = n; }
        public AFD getAfd() { return afd; }
        public void setAfd(AFD a) { this.afd = a; }
        public AFD getMinAfd() { return minAfd; }
        public void setMinAfd(AFD a) { this.minAfd = a; }
        public String getInput() { return input; }
        public void setInput(String i) { this.input = i; }
    }

    public static class VerificationRequest {
        private AFND nfa;
        private AFD afd;
        private AFD minAfd;
        private List<String> testStrings;

        public AFND getNfa() { return nfa; }
        public void setNfa(AFND n) { this.nfa = n; }
        public AFD getAfd() { return afd; }
        public void setAfd(AFD a) { this.afd = a; }
        public AFD getMinAfd() { return minAfd; }
        public void setMinAfd(AFD a) { this.minAfd = a; }
        public List<String> getTestStrings() { return testStrings; }
        public void setTestStrings(List<String> t) { this.testStrings = t; }
    }
}
