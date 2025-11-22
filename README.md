# Sudoku con Grafos - Proyecto EDAII

## 🎯 Descripción

Solucionador de Sudoku usando **Coloración de Grafos**.

- **81 nodos** (celdas 9×9)
- **~810 aristas** (restricciones entre celdas)
- **Arquitectura MVC** (Modelo-Vista-Controlador)

## 🧩 Conceptos de Grafos Utilizados

- **Nodos y aristas**: Estructura básica del grafo
- **Grado de nodos**: Cada nodo tiene ~20 vecinos
- **Vecindad**: Validación de valores entre nodos conectados
- **Coloración de grafos**: Asignar valores 1-9 como "colores"
- **Búsqueda recursiva**: Explorar posibilidades y retroceder si falla

## 🚀 Ejecución Rápida

```bash
./compile.sh && ./run.sh
```

## 📊 Requerimientos Cumplidos

✅ Cargar/generar nodos y aristas (automático + CSV/TXT)  
✅ Visualización del grafo (información de nodos y aristas)  
✅ Menú de opciones para ejecutar algoritmo  
✅ Resultados detallados (pasos, tiempo, log de eventos)  
✅ Arquitectura MVC completa

## 🔍 Algoritmo de Coloración

**Cómo funciona:**

1. **Buscar nodo vacío**: Se selecciona el nodo (celda) con menos valores posibles disponibles
2. **Obtener colores válidos**: Para valores del 1 al 9, verificar cuáles NO están en los vecinos
3. **Asignar color**: Probar cada valor válido en el nodo
4. **Verificar vecinos**: Usar las aristas del grafo para validar restricciones
5. **Recursión**: Continuar con el siguiente nodo vacío
6. **Retroceder**: Si no funciona ningún valor, volver atrás y probar otra opción

**Heurística usada:**
- Elegir primero el nodo con menos opciones disponibles
- Esto reduce las ramificaciones y acelera la búsqueda

## 📊 Estructura del Grafo

```
proyecto_IBIM/
├── src/
│   ├── Main.java                          # Punto de entrada
│   ├── model/
│   │   ├── SudokuBoard.java              # Tablero
│   │   └── SudokuGraphModel.java         # Modelo MVC
│   ├── view/
│   │   └── SudokuGraphView.java          # Vista JavaFX
│   ├── controller/
│   │   └── SudokuGraphController.java    # Controlador MVC
│   ├── graph/
│   │   ├── SudokuGraph.java              # Grafo (81 nodos)
│   │   └── SimpleGraphSolver.java        # Solver simple
│   ├── generator/
│   │   └── SudokuGenerator.java          # Generador
│   └── solver/
│       └── SudokuSolver.java             # Backtracking base
├── ejemplos/
│   ├── sudoku_facil.csv                  # Ejemplo CSV
│   ├── sudoku_medio.csv  
│   ├── sudoku_facil.txt                  # Ejemplo TXT
│   └── sudoku_medio.txt
├── compile.sh                             # Script compilación
└── run.sh                                 # Script ejecución
```

## 📥 Carga de Datos

### Generación Automática
Menú → Generar → Seleccionar dificultad (Fácil/Medio/Difícil)

### Formato CSV (fila,columna,valor)
```csv
# ejemplos/sudoku_medio.csv
0,0,5
0,1,3
0,4,7
```

### Formato TXT (matriz 9×9)
```txt
# ejemplos/sudoku_medio.txt
530070000
600195000
098000060
```

### Cargar desde Archivo
1. Ejecuta: `./run.sh`
2. Menú → Archivo → Cargar desde CSV/TXT
3. Selecciona archivo en `ejemplos/`

## 🎨 Interfaz Gráfica

### Panel Izquierdo
- Tablero Sudoku 9×9
- Información del grafo (nodos, aristas)

### Panel Central
- Selector de dificultad
- Botones: Nuevo Puzzle, Resolver, Limpiar
- Estadísticas: Pasos, tiempo
- Configuración: FC, AC-3, velocidad

### Panel Derecho
- Log de eventos con timestamps
- Registro de operaciones

### Colores
- **Negro**: Números originales (fijos)
- **Azul**: Celda siendo probada
- **Rojo**: Backtracking
- **Verde**: Solución encontrada

## 📈 Estructura del Grafo

### Nodos (81 total)
Cada celda del Sudoku es un nodo con:
- `row`, `col`: Posición en el tablero
- `valor`: Número asignado (0 si vacío)
- `vecinos`: Set de nodos conectados (~20)

### Aristas (~810 total)
Un nodo está conectado con:
- **8 nodos** en la misma fila
- **8 nodos** en la misma columna
- **4 nodos** en el mismo subcuadro 3×3
- **Total**: ~20 vecinos por nodo

### Validación por Vecindad
Dos nodos conectados por una arista NO pueden tener el mismo valor (color).

---

**Proyecto EDAII - Estructura de Datos 2** © 2024
