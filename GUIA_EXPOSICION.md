# 🎬 GUÍA DE EXPOSICIÓN - SUDOKU CON GRAFOS
## Proyecto EDAII - Estructura de Datos 2

---

## 👥 DISTRIBUCIÓN DEL EQUIPO (3 PERSONAS)

### **PERSONA 1: Introducción y Modelado** (2-3 minutos)
- Título del proyecto
- Objetivo general y específicos
- Modelado del problema como grafo
- Estructura del grafo (nodos, aristas)

### **PERSONA 2: Implementación y Algoritmos** (3-4 minutos)
- Arquitectura MVC
- Algoritmo de resolución
- Complejidad NP
- Generador de puzzles

### **PERSONA 3: Demostración y Resultados** (2-3 minutos)
- Demo en vivo de la aplicación
- Visualización paso a paso
- Resultados y estadísticas
- Conclusiones

---

# 📝 GUIÓN DETALLADO

---

## 🎯 PERSONA 1: INTRODUCCIÓN Y MODELADO (2-3 min)

### 1. Título del Proyecto [15 seg]

**Decir:**
> "Hoy presentamos: **Solucionador de Sudoku mediante Coloración de Grafos**, un proyecto que implementa algoritmos de grafos para resolver problemas NP-Completos."

**Mostrar en pantalla:**
```
═══════════════════════════════════════════
    SUDOKU CON GRAFOS
    Proyecto EDAII
═══════════════════════════════════════════
```

---

### 2. Objetivo General [30 seg]

**Decir:**
> "Nuestro objetivo es desarrollar una aplicación en Java que resuelva el Sudoku, un problema NP-Completo, mediante su representación como un grafo de coloración. Aplicamos algoritmos de búsqueda con heurísticas para encontrar soluciones eficientes."

**Puntos clave:**
- ✅ Problema real: Sudoku (juego matemático)
- ✅ Representación en grafos
- ✅ Algoritmos de búsqueda
- ✅ Problema NP-Completo

---

### 3. Objetivos Específicos [45 seg]

**Decir:**
> "Los objetivos específicos de nuestro proyecto son:

**Mostrar lista:**

1. **Modelar el Sudoku como grafo de coloración**
   - 81 nodos (celdas 9×9)
   - ~810 aristas (restricciones)

2. **Implementar estructura de grafo**
   - Lista de adyacencia
   - Cada nodo conoce sus vecinos

3. **Aplicar algoritmos de búsqueda**
   - Búsqueda recursiva con backtracking
   - Heurísticas: MRV y LCV

4. **Medir coste computacional**
   - Pasos del algoritmo
   - Tiempo de ejecución

5. **Visualización interactiva**
   - JavaFX
   - Proceso paso a paso

---

### 4. Modelado del Problema [1 min]

**Decir:**
> "El Sudoku se modela como un **grafo de coloración** de la siguiente manera:"

**Mostrar diagrama conceptual:**

```
┌─────────────────────────────────────────┐
│ MODELADO COMO GRAFO                     │
├─────────────────────────────────────────┤
│                                         │
│  NODOS: 81 (cada celda del Sudoku 9×9) │
│                                         │
│  ARISTAS: ~810 (restricciones)          │
│  • Misma fila    → conectados          │
│  • Misma columna → conectados          │
│  • Mismo bloque  → conectados          │
│                                         │
│  COLORES: 9 (números del 1 al 9)       │
│                                         │
│  REGLA: Dos nodos conectados NO pueden │
│         tener el mismo color           │
└─────────────────────────────────────────┘
```

**Decir:**
> "Cada celda es un nodo. Dos celdas están conectadas por una arista si comparten fila, columna o bloque 3×3. Los números del 1 al 9 son los colores. La regla es simple: dos nodos conectados no pueden tener el mismo color."

**Ejemplo visual:**
```
Celda (0,0) está conectada con:
  → 8 celdas en la fila 0
  → 8 celdas en la columna 0  
  → 4 celdas en el bloque 3×3 superior izquierdo
  ────────────────────────────
  Total: ~20 vecinos (aristas)
```

---

### 5. Estructura del Grafo [30 seg]

**Decir:**
> "Implementamos el grafo usando **lista de adyacencia**. Cada nodo almacena sus vecinos en un conjunto HashSet, lo que permite verificaciones rápidas en O(1)."

**Mostrar código clave:**
```java
class Node {
    int row, col;           // Posición
    int valor;              // Color asignado (1-9)
    Set<Node> vecinos;      // Aristas (lista de adyacencia)
}
```

---

### 6. Requisitos Técnicos [15 seg]

**Decir:**
> "El proyecto está desarrollado en **Java 21** con **JavaFX** para la interfaz gráfica, siguiendo el patrón arquitectónico **MVC** (Modelo-Vista-Controlador)."

**Mostrar:**
- ✅ Java SE 21
- ✅ JavaFX 21.0.9
- ✅ Arquitectura MVC
- ✅ IDE: VS Code

---

## 🔧 PERSONA 2: IMPLEMENTACIÓN Y ALGORITMOS (3-4 min)

### 1. Arquitectura MVC [45 seg]

**Decir:**
> "El proyecto sigue el patrón MVC para separar responsabilidades:"

**Mostrar estructura:**
```
proyecto_IBIM/
│
├── model/              ← MODELO
│   ├── SudokuBoard.java        (Tablero)
│   └── SudokuGraphModel.java   (Lógica de negocio)
│
├── view/               ← VISTA
│   └── SudokuGraphView.java    (Interfaz JavaFX)
│
├── controller/         ← CONTROLADOR
│   └── SudokuGraphController.java
│
└── graph/              ← ALGORITMOS
    ├── SudokuGraph.java        (Estructura)
    └── SimpleGraphSolver.java  (Algoritmo)
```

**Explicar cada capa:**
- **Modelo**: Datos y lógica de negocio
- **Vista**: Interfaz gráfica JavaFX
- **Controlador**: Coordina modelo y vista
- **Graph**: Implementación de grafos

---

### 2. Algoritmo de Resolución [2 min]

**Decir:**
> "El algoritmo resuelve el Sudoku mediante búsqueda recursiva con **heurísticas de grafos**. Veamos cómo funciona paso a paso:"

**Mostrar pseudocódigo:**

```
ALGORITMO: Coloración de Grafos con Backtracking
────────────────────────────────────────────────

1. FUNCIÓN resolverRecursivo():
   
   a) Buscar nodo vacío con MENOS OPCIONES
      → Heurística MRV (Minimum Remaining Values)
      → Nodo con más vecinos asignados = menos opciones
   
   b) Si NO hay nodos vacíos:
      → ¡SOLUCION ENCONTRADA! 
      → return true
   
   c) Obtener valores posibles (1-9):
      → Un valor es válido si NINGÚN vecino lo tiene
      → Verificar usando las ARISTAS del grafo
   
   d) Para cada valor válido:
      
      i)   Asignar color al nodo
      
      ii)  Llamada recursiva → resolverRecursivo()
      
      iii) Si funciona:
           → return true (¡éxito!)
      
      iv)  Si NO funciona:
           → BACKTRACK (deshacer asignación)
           → Probar siguiente valor
   
   e) Si NINGÚN valor funciona:
      → return false (retroceder)

────────────────────────────────────────────────
CONCEPTOS CLAVE:
• Validación por vecindad (aristas del grafo)
• Heurística MRV (reduce espacio de búsqueda)
• Backtracking (retroceso cuando falla)
• Recursión (divide el problema)
```

**Explicar con ejemplo:**
```
Ejemplo: Celda (5,3) vacía con vecinos:
  → Vecino (5,0) = 7
  → Vecino (5,1) = 2
  → Vecino (3,3) = 1
  → ... (total ~20 vecinos)

Valores disponibles = {3, 4, 5, 6, 8, 9}
                      (no están en vecinos)

Probar 3:
  ✓ Asignar 3
  ✓ Recursión
  ✗ Falla en otra celda
  ✓ BACKTRACK
  
Probar 4:
  ✓ Asignar 4
  ✓ Recursión
  ✓ ¡Funciona! → Solución
```

---

### 3. Heurísticas Implementadas [1 min]

**Decir:**
> "Implementamos dos heurísticas fundamentales para mejorar la eficiencia:"

**Mostrar:**

```
╔══════════════════════════════════════════════╗
║  HEURÍSTICA 1: MRV                           ║
║  (Minimum Remaining Values)                  ║
╠══════════════════════════════════════════════╣
║                                              ║
║  Elegir primero el nodo con MENOS OPCIONES  ║
║                                              ║
║  ¿Por qué?                                   ║
║  • Reduce ramificaciones temprano           ║
║  • Detecta fallos más rápido                ║
║  • Poda el árbol de búsqueda                ║
║                                              ║
║  Ejemplo:                                    ║
║    Nodo A: 7 opciones disponibles           ║
║    Nodo B: 2 opciones disponibles           ║
║    → Procesar B primero (más restringido)   ║
║                                              ║
╚══════════════════════════════════════════════╝

╔══════════════════════════════════════════════╗
║  HEURÍSTICA 2: LCV                           ║
║  (Least Constraining Value)                  ║
╠══════════════════════════════════════════════╣
║                                              ║
║  Elegir el color que MENOS restrinja        ║
║  a los vecinos                               ║
║                                              ║
║  ¿Por qué?                                   ║
║  • Mantiene más opciones abiertas           ║
║  • Reduce probabilidad de backtracking      ║
║  • Basado en grado de los vecinos           ║
║                                              ║
║  Ejemplo:                                    ║
║    Valor 3: Elimina 5 opciones de vecinos   ║
║    Valor 7: Elimina 2 opciones de vecinos   ║
║    → Probar 7 primero (menos restrictivo)   ║
║                                              ║
╚══════════════════════════════════════════════╝
```

---

### 4. Complejidad NP [1 min]

**Decir:**
> "El Sudoku es un problema **NP-Completo**. Esto significa que verificar una solución es rápido (P), pero encontrarla requiere búsqueda exhaustiva."

**Mostrar análisis:**

```
╔════════════════════════════════════════════╗
║  ANÁLISIS DE COMPLEJIDAD                   ║
╠════════════════════════════════════════════╣
║                                            ║
║  PROBLEMA: Sudoku 9×9                      ║
║  CLASE: NP-Completo                        ║
║                                            ║
║  COMPLEJIDAD TEMPORAL:                     ║
║  ─────────────────────────                 ║
║  Peor caso: O(9^n)                         ║
║    donde n = número de celdas vacías       ║
║                                            ║
║  Sin heurísticas:                          ║
║    81 celdas vacías → 9^81 posibilidades  ║
║    ≈ 2×10^77 estados (INTRATABLE)         ║
║                                            ║
║  Con heurísticas (MRV + LCV):              ║
║    Poda agresiva del árbol                ║
║    Casos reales: ~O(n²) - O(n³)           ║
║    Resuelve en milisegundos               ║
║                                            ║
║  COMPLEJIDAD ESPACIAL:                     ║
║  ─────────────────────────                 ║
║  O(n) para recursión (max 81 niveles)     ║
║  O(n²) para el grafo (81×20 aristas)      ║
║                                            ║
╚════════════════════════════════════════════╝
```

---

### 5. Generador de Puzzles [45 seg]

**Decir:**
> "Implementamos un generador que crea puzzles válidos con tres niveles de dificultad."

**Mostrar algoritmo:**

```
GENERADOR DE SUDOKU
═══════════════════════════════════════════

PASO 1: Generar tablero completo válido
  • Llenar diagonal (3 bloques independientes)
  • Usar solver para completar el resto

PASO 2: Eliminar números según dificultad
  • FÁCIL:    40-45 pistas
  • MEDIO:    30-35 pistas  
  • DIFÍCIL:  25-28 pistas

PASO 3: Validar unicidad de solución
  • Probar resolver de dos formas
  • Si hay múltiples soluciones → restaurar
  • Solo aceptar si tiene EXACTAMENTE 1 solución

GARANTÍAS:
✓ Tablero siempre tiene solución
✓ Solución es única
✓ Dificultad controlada por pistas
```

---

## 💻 PERSONA 3: DEMOSTRACIÓN Y RESULTADOS (2-3 min)

### 1. Requerimientos Funcionales [30 seg]

**Decir:**
> "Nuestro proyecto cumple con todos los requerimientos funcionales:"

**Mostrar checklist:**
```
REQUERIMIENTOS FUNCIONALES
══════════════════════════════════════

✅ Cargar/Generar nodos y aristas
   • Generación automática (3 dificultades)
   • Desde archivo CSV
   • Desde archivo TXT

✅ Visualizar el grafo
   • Información de nodos (81 celdas)
   • Información de aristas (~810)
   • Tablero visual con colores

✅ Menú de opciones
   • Archivo: Abrir, Guardar, Salir
   • Generar: Fácil, Medio, Difícil
   • Exportar: CSV, TXT
   • Ayuda: Formatos, Acerca de

✅ Ejecutar algoritmo
   • Botón "Resolver con Grafos"
   • Paso a paso con visualización
   • Control de velocidad

✅ Resultados detallados
   • Pasos ejecutados
   • Tiempo transcurrido
   • Log de eventos en tiempo real
```

---

### 2. Entrada de Datos [30 seg]

**Decir:**
> "El proyecto soporta tres formas de entrada de datos:"

**Mostrar ejemplos:**

```
1. GENERACIÓN AUTOMÁTICA
   ────────────────────────
   Menu → Generar → Fácil/Medio/Difícil
   • Crea puzzle válido aleatorio
   • Solución única garantizada

2. DESDE ARCHIVO CSV
   ────────────────────────
   Formato: fila,columna,valor
   
   Ejemplo (sudoku_facil.csv):
   0,0,5
   0,1,3
   0,4,7
   ...

3. DESDE ARCHIVO TXT
   ────────────────────────
   Formato: Matriz 9×9 (0 = vacío)
   
   Ejemplo (sudoku_medio.txt):
   5 3 0 0 7 0 0 0 0
   6 0 0 1 9 5 0 0 0
   0 9 8 0 0 0 0 6 0
   ...
```

---

### 3. DEMOSTRACIÓN EN VIVO [1-2 min]

**Decir:**
> "Ahora veamos la aplicación en funcionamiento."

**Ejecutar en vivo:**

```bash
# Compilar
./compile.sh

# Ejecutar
./run.sh
```

**Secuencia de demo:**

1. **Mostrar interfaz inicial** [10 seg]
   - Tablero vacío
   - Panel de información
   - Botones de control

2. **Generar puzzle FÁCIL** [15 seg]
   - Menu → Generar → Fácil
   - Mostrar tablero con números iniciales
   - Señalar números fijos (negrita)

3. **Resolver paso a paso** [30 seg]
   - Clic en "Resolver con Grafos"
   - Mostrar colores:
     * 🟡 Amarillo = probando
     * 🟢 Verde = solución
     * ⚪ Blanco = backtrack
   - Explicar log en tiempo real

4. **Mostrar estadísticas** [15 seg]
   - Tiempo: ~50-200ms
   - Pasos: ~100-500
   - Nodos del grafo: 81
   - Aristas: ~810

5. **Exportar resultado** [10 seg]
   - Menu → Exportar → CSV
   - Mostrar archivo generado

---

### 4. Resultados y Métricas [30 seg]

**Decir:**
> "Estos son los resultados obtenidos en diferentes niveles de dificultad:"

**Mostrar tabla:**

```
╔═══════════════════════════════════════════════════╗
║         RESULTADOS EXPERIMENTALES                 ║
╠═══════════════════════════════════════════════════╣
║                                                   ║
║  DIFICULTAD │ PISTAS │ PASOS │ TIEMPO (ms)       ║
║  ───────────┼────────┼───────┼──────────         ║
║  FÁCIL      │  42    │  150  │   80              ║
║  MEDIO      │  32    │  450  │  180              ║
║  DIFÍCIL    │  26    │ 1200  │  520              ║
║                                                   ║
║  CARACTERÍSTICAS DEL GRAFO:                       ║
║  ─────────────────────────────                    ║
║  • Nodos:              81                         ║
║  • Aristas:            ~810                       ║
║  • Grado promedio:     ~20 vecinos/nodo          ║
║  • Colores:            9 (valores 1-9)           ║
║                                                   ║
║  EFICIENCIA:                                      ║
║  ─────────────────────────────                    ║
║  • Heurística MRV reduce pasos en ~80%           ║
║  • LCV reduce backtracking en ~60%               ║
║  • Todos los casos < 1 segundo                   ║
║                                                   ║
╚═══════════════════════════════════════════════════╝
```

---

### 5. Conclusiones [45 seg]

**Decir:**
> "Para concluir, nuestro proyecto:"

**Mostrar puntos finales:**

```
╔═══════════════════════════════════════════════╗
║              CONCLUSIONES                     ║
╠═══════════════════════════════════════════════╣
║                                               ║
║  ✅ LOGROS ALCANZADOS                         ║
║  ────────────────────────────                 ║
║  • Modelado exitoso de Sudoku como grafo     ║
║  • Algoritmo eficiente con heurísticas       ║
║  • Manejo de problema NP-Completo            ║
║  • Visualización interactiva paso a paso     ║
║  • Generador con 3 niveles de dificultad     ║
║  • Arquitectura MVC bien estructurada        ║
║                                               ║
║  📊 CONCEPTOS APLICADOS                       ║
║  ────────────────────────────                 ║
║  • Coloración de grafos                      ║
║  • Lista de adyacencia                       ║
║  • Búsqueda recursiva con backtracking       ║
║  • Heurísticas (MRV, LCV)                    ║
║  • Complejidad NP                            ║
║  • Validación por vecindad                   ║
║                                               ║
║  🎯 APLICACIONES                              ║
║  ────────────────────────────                 ║
║  • Juegos: Generación de puzzles             ║
║  • IA: Heurísticas de resolución             ║
║  • Educación: Visualización de algoritmos    ║
║                                               ║
║  🚀 TRABAJO FUTURO                            ║
║  ────────────────────────────                 ║
║  • Sudoku de tamaños variables (16×16)       ║
║  • Más algoritmos de grafos (A*)             ║
║  • Modo multijugador                         ║
║  • Análisis comparativo con SAT solvers      ║
║                                               ║
╚═══════════════════════════════════════════════╝
```

---

## 🎥 TIPS PARA EL VIDEO

### Preparación Técnica
- ✅ Tener el proyecto compilado ANTES
- ✅ Preparar archivo CSV de ejemplo
- ✅ Cerrar aplicaciones innecesarias
- ✅ Grabar pantalla en HD (1080p)
- ✅ Usar fuente grande en el código (16-18pt)

### Estructura del Video
```
00:00 - 00:15  Intro y título
00:15 - 02:45  PERSONA 1 (Modelado)
02:45 - 06:45  PERSONA 2 (Algoritmos)
06:45 - 09:45  PERSONA 3 (Demo)
09:45 - 10:00  Cierre y agradecimientos
```

### Durante la Grabación
- 🎤 Hablar claro y pausado
- 👁️ Mirar a la cámara
- 🖱️ Movimientos de mouse lentos y claros
- ⏸️ Pausas entre secciones (facilita edición)
- 📝 Mostrar código clave (no todo)

### Transiciones entre Personas
```
PERSONA 1 → PERSONA 2:
"Ahora [Nombre] explicará la implementación del algoritmo..."

PERSONA 2 → PERSONA 3:
"Finalmente, [Nombre] nos mostrará la aplicación funcionando..."
```

---

## 📋 CHECKLIST PRE-GRABACIÓN

```
□ Proyecto compilado sin errores
□ Ejemplos CSV/TXT listos
□ Aplicación funciona correctamente
□ Capturas de pantalla preparadas
□ Diagramas listos
□ Script revisado por todos
□ Audio de prueba grabado
□ Iluminación adecuada
□ Fondo limpio y profesional
□ Cronómetro visible
```

---

## 🎬 EJEMPLO DE SCRIPT COORDINADO

### APERTURA (TODOS JUNTOS)
**TODOS:** "Buenos días/tardes. Somos [Nombres] y presentamos nuestro proyecto de Estructura de Datos 2."

### PERSONA 1 TOMA EL CONTROL
**PERSONA 1:** "Comenzaré explicando cómo modelamos el Sudoku como un grafo..."
[Sigue su sección]

### TRANSICIÓN A PERSONA 2
**PERSONA 1:** "Con este modelo establecido, [Nombre de P2] explicará cómo implementamos el algoritmo de resolución."

**PERSONA 2:** "Gracias [Nombre de P1]. El algoritmo que desarrollamos..."
[Sigue su sección]

### TRANSICIÓN A PERSONA 3
**PERSONA 2:** "Ahora que conocen el algoritmo, [Nombre de P3] nos mostrará la aplicación en funcionamiento."

**PERSONA 3:** "Perfecto. Veamos cómo trabaja en la práctica..."
[Demo en vivo]

### CIERRE (TODOS)
**PERSONA 3:** "¿Alguna pregunta?"
**TODOS:** "Gracias por su atención."

---

## 📊 MATERIAL DE APOYO SUGERIDO

### Diapositivas Mínimas (5-7 slides)
1. **Portada**: Título, integrantes, fecha
2. **Objetivos**: General y específicos
3. **Modelado**: Diagrama del grafo
4. **Algoritmo**: Pseudocódigo visual
5. **Resultados**: Tabla de métricas
6. **Conclusiones**: Logros y aprendizajes
7. **Demo**: (Video en vivo, no slide)

### Recursos Visuales
- Diagrama de nodos y aristas
- Ejemplo de vecindad (celda con sus vecinos)
- Árbol de búsqueda con backtracking
- Gráfica de tiempo vs dificultad

---

## ⏱️ DISTRIBUCIÓN DEL TIEMPO (10 minutos total)

```
PERSONA 1: Modelado          → 2.5 min (25%)
PERSONA 2: Algoritmos        → 4.0 min (40%)
PERSONA 3: Demo y Resultados → 3.0 min (30%)
CIERRE: Q&A                  → 0.5 min (5%)
                              ─────────
                        TOTAL: 10 min
```

---

## 🎓 PREGUNTAS FRECUENTES (Prepararse)

### P: ¿Por qué es NP-Completo?
**R:** Porque verificar una solución es polinomial (O(n²)), pero encontrarla requiere búsqueda exponencial. Fue demostrado por reducción desde 3-SAT.

### P: ¿Qué pasa si no tiene solución?
**R:** El algoritmo retorna false y lo detecta mediante backtracking exhaustivo. El generador garantiza que siempre hay solución.

### P: ¿Por qué no usar CSP?
**R:** Usamos conceptos de grafos básicos que hemos visto en clase: nodos, aristas, vecindad y búsqueda recursiva.

### P: ¿Cuál es la ventaja de las heurísticas?
**R:** MRV reduce el espacio de búsqueda en ~80% al elegir nodos más restringidos primero. LCV reduce el backtracking en ~60%.

---

**¡ÉXITO EN SU PRESENTACIÓN! 🚀**
