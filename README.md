# APE 005 — Conversión AFND → AFD y Minimización

**Práctica Nro. 5 | Teoría de Autómatas y Computabilidad Avanzada**  
**Autores:** Manuel Santiago Tamayo Moreno & Luis David Armijos Roblez  
**Docente:** José O. Guamán Q. | **Ciclo:** 6to | **Universidad Nacional de Loja**

---

## 📋 Descripción del Proyecto

Sistema web académico que implementa de forma **manual y completa** el proceso de:

1. **Conversión AFND → AFD** mediante el algoritmo de construcción de subconjuntos.
2. **Minimización de AFD** mediante la tabla de equivalencia de pares de estados.
3. **Verificación experimental** de equivalencia con 20 cadenas de prueba.

Los tres autómatas trabajados son los mismos de la práctica APE 005:
- 🧬 **Bioinformática:** Reconocimiento de secuencias genéticas — patrón `K G X* F`
- 📡 **IoT Telemetría:** Validación de protocolo — patrón `HDR (TEMP|HUM)* CRC`
- 🛒 **Comportamiento de Usuario:** Análisis de compras — patrón `HOME SEARCH+ CART`

> **Nota sobre el ejercicio de Comportamiento de Usuario:** El AFD obtenido por subconjuntos ya se encuentra en su forma mínima. Aplicar la minimización resultaría en un autómata que violaría el lenguaje formal reconocido, por lo que ese ejercicio solo llega hasta la conversión a AFD.

---

## 🎯 Objetivo Académico

Demostrar que el AFND original, el AFD por subconjuntos y el AFD minimizado son equivalentes — es decir, reconocen exactamente el mismo lenguaje formal — implementando manualmente los algoritmos sin usar librerías de teoría de autómatas.

---

## 🛠 Tecnologías

| Capa        | Tecnología          | Versión       | Uso                                          |
|-------------|---------------------|---------------|----------------------------------------------|
| Backend     | Java                | 17            | Lógica de autómatas, algoritmos              |
| Backend     | Spring Boot         | 3.2.5         | API REST, serialización JSON                 |
| Backend     | Maven               | 3.x           | Gestión de dependencias                      |
| Frontend    | React               | 18.2          | UI interactiva                               |
| Frontend    | JavaScript (ES2022) | —             | Lógica del cliente                           |
| Frontend    | CSS moderno         | —             | Estilos, tema oscuro académico               |

**Sin librerías de autómatas:** toda la lógica algorítmica es implementación manual.

---

## 🏗 Arquitectura

El proyecto usa una **arquitectura por capas** en el backend:

```
Backend (Spring Boot)
├── model/        — POJOs: AFND, AFD, resultados
├── algorithm/    — Algoritmos puros sin dependencias de Spring
│   ├── SubsetConstructionAlgorithm  (AFND → AFD)
│   ├── MinimizationAlgorithm        (AFD → AFD mínimo)
│   └── SimulationAlgorithm          (simulación de cadenas)
├── service/      — AutomataService: orquesta algoritmos, datos precargados
├── controller/   — AutomataController: expone REST endpoints
└── dto/          — Data Transfer Objects
```

**Frontend (React):**
- `App.jsx` — estado global, navegación por tabs
- `components/` — visualizadores, tablas, paneles de pasos
- `utils/api.js` — cliente HTTP para el backend

**Separación de responsabilidades:**
- El backend calcula todo; el frontend solo presenta y solicita.
- Los algoritmos están en clases puras, sin anotaciones Spring, para facilitar pruebas unitarias.

---

## 📁 Estructura de Carpetas

```
APE005/
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/ape005/
│       ├── AutomataApplication.java
│       ├── CorsConfig.java
│       ├── algorithm/
│       │   ├── SubsetConstructionAlgorithm.java
│       │   ├── MinimizationAlgorithm.java
│       │   └── SimulationAlgorithm.java
│       ├── model/
│       │   ├── AFND.java
│       │   ├── AFD.java
│       │   ├── SubsetConstructionResult.java
│       │   ├── MinimizationResult.java
│       │   └── SimulationResult.java
│       ├── service/
│       │   └── AutomataService.java
│       ├── controller/
│       │   └── AutomataController.java
│       └── dto/
│           └── DTOs.java
└── frontend/
    ├── package.json
    ├── public/index.html
    └── src/
        ├── index.js
        ├── App.jsx
        ├── styles/global.css
        ├── utils/api.js
        └── components/
            ├── AutomataVisualizer.jsx
            ├── TransitionTable.jsx
            ├── SubsetStepsPanel.jsx
            ├── MinimizationPanel.jsx
            ├── SimulationPanel.jsx
            └── ExperimentalVerification.jsx
```

---

## ⚙️ Instalación y Ejecución

### Requisitos Previos

- **Java 17+** (`java -version`)
- **Maven 3.6+** (`mvn -version`)
- **Node.js 18+** y **npm** (`node -v`)

### 1. Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

El servidor inicia en `http://localhost:8081`.  
Verificar: `http://localhost:8081api/automata/health`

### 2. Frontend (React)

```bash
cd frontend
npm install
npm start
```

La app abre en `http://localhost:3000`.

---

## 🔌 Endpoints del Backend

| Método | Endpoint                          | Descripción                                  |
|--------|-----------------------------------|----------------------------------------------|
| GET    | `/api/automata/health`            | Estado del servidor                          |
| GET    | `/api/automata/preconfigured`     | Los 3 autómatas precargados de la práctica   |
| GET    | `/api/automata/test-strings/{id}` | 20 cadenas de prueba para el autómata `id`   |
| POST   | `/api/automata/convert`           | AFND → AFD (subconjuntos)                    |
| POST   | `/api/automata/minimize`          | AFD → AFD minimizado                         |
| POST   | `/api/automata/simulate/nfa`      | Simular cadena en AFND                       |
| POST   | `/api/automata/simulate/afd`      | Simular cadena en AFD                        |
| POST   | `/api/automata/simulate/all`      | Simular en los 3 autómatas                   |
| POST   | `/api/automata/verify`            | Verificación experimental (20 cadenas)       |

**Ejemplo `/api/automata/convert` (body):**
```json
{
  "states": ["q0","q1","q2","q3","q4"],
  "alphabet": ["K","G","X","F"],
  "initialState": "q0",
  "acceptingStates": ["q4"],
  "transitions": {
    "q0": { "K": ["q0","q1"], "G": ["q0"], "X": ["q0"], "F": ["q0"] },
    "q1": { "G": ["q2"] },
    "q2": { "X": ["q3"], "F": ["q4"] },
    "q3": { "X": ["q3"], "F": ["q4"] }
  }
}
```

---

## 🧮 Algoritmos Implementados

### 1. Construcción de Subconjuntos (Subset Construction)

**Archivo:** `SubsetConstructionAlgorithm.java`

```
Entrada: AFND = (Q, Σ, δ, q0, F)
Salida:  AFD  = (Q', Σ, δ', {q0}, F')

1. Q' = { {q0} }; marcar {q0} como no procesado
2. MIENTRAS haya estados no procesados en Q':
   a. Tomar subconjunto S ∈ Q' sin procesar
   b. Para cada símbolo a ∈ Σ:
        T = ∪{ δ(q, a) | q ∈ S }
        δ'(S, a) = T
        Si T ∉ Q': agregar T a Q'
3. F' = { S ∈ Q' | S ∩ F ≠ ∅ }
```

**Complejidad:** O(2^n) estados en el peor caso.

### 2. Minimización por Tabla de Equivalencia

**Archivo:** `MinimizationAlgorithm.java`

```
Entrada: AFD = (Q, Σ, δ, q0, F)
Salida:  AFD mínimo

Paso 0: Marcar X todos los pares (p, q) donde uno es final y el otro no.
Repetir:
  Para cada par (p, q) no marcado:
    Para cada símbolo a ∈ Σ:
      Si el par (δ(p,a), δ(q,a)) está marcado:
        Marcar (p, q) y continuar
Hasta: ningún nuevo par se marca en la iteración
Fusionar: estados no marcados (equivalentes) en una sola clase
```

**Complejidad:** O(n² × |Σ|) por iteración.

### 3. Simulación de Cadenas

**Archivo:** `SimulationAlgorithm.java`

- **AFND:** Mantiene el conjunto de estados activos en cada paso (simulación por subconjuntos).
- **AFD:** Sigue un único estado determinista; estado trampa = ∅.

---

## 🖥 Interfaces del Frontend

1. **AFND Original** — Diagrama SVG + tabla de transiciones con estado inicial y finales marcados.
2. **Conversión (Subconjuntos)** — Tabla de equivalencias + pasos detallados expandibles + diagrama AFD.
3. **Minimización** — Tabla de pares con razones, iteraciones, estados fusionados + diagrama AFD minimizado.
4. **Simulación** — Input libre, trayectoria paso a paso en los 3 autómatas, indicador de consistencia.
5. **Verificación Experimental** — 20 cadenas predefinidas, tabla comparativa, indicador de equivalencia.

---

## 🧪 Cadenas de Prueba (Resumen)

### Bioinformática (`K G X* F`)

| Cadena     | Resultado |
|------------|-----------|
| KGXF       | Accept    |
| KKKGF      | Accept    |
| KGF        | Accept    |
| KFKXKGXF   | Accept    |
| KGXXXF     | Accept    |
| FGXK       | Reject    |
| XXXKKK     | Reject    |
| FFFFF      | Reject    |

*(20 cadenas en total — ver verificación experimental)*

---

## 📚 Referencias

1. Hopcroft, J. E., Motwani, R., & Ullman, J. D. (2006). *Introduction to Automata Theory, Languages, and Computation* (3rd ed.). Pearson.
2. Alrawashdeh, T. et al. (2024). Provisioning Deterministic Finite Automata for QoS Monitoring. *IEEE Access*, 12.
3. Guamán, J. (2026). Material de clase semanas 3 y 4. Universidad Nacional de Loja.
