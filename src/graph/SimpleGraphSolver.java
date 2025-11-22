package graph;

import graph.SudokuGraph.Node;
import java.util.*;

/**
 * SOLVER DE SUDOKU CON COLORACIÓN DE GRAFOS
 * 
 * Resuelve el Sudoku modelándolo como un problema de coloración:
 * - 81 nodos (celdas)
 * - ~810 aristas (restricciones)
 * - 9 colores (números 1-9)
 * - Nodos conectados no pueden tener el mismo color
 * 
 * ALGORITMO:
 * 1. Buscar nodo vacío con menos opciones
 * 2. Obtener valores posibles (colores no usados por vecinos)
 * 3. Probar cada valor válido
 * 4. Validar usando aristas del grafo (vecinos)
 * 5. Continuar recursivamente
 * 6. Retroceder si no funciona
 * 
 * CONCEPTOS DE GRAFOS USADOS:
 * - Nodos y aristas
 * - Grado de nodos (número de vecinos)
 * - Validación por vecindad
 * - Búsqueda recursiva
 */
public class SimpleGraphSolver {
    
    private SudokuGraph graph;
    private int pasos;
    private List<Movimiento> historial;
    
    public interface SolverListener {
        void onProbe(int row, int col, int value);
        void onBacktrack(int row, int col);
        void onSolution(int row, int col, int value);
    }
    
    private SolverListener listener;
    
    private static class Movimiento {
        Node nodo;
        int valor;
        
        Movimiento(Node nodo, int valor) {
            this.nodo = nodo;
            this.valor = valor;
        }
    }
    
    public SimpleGraphSolver(SudokuGraph graph) {
        this.graph = graph;
        this.pasos = 0;
        this.historial = new ArrayList<>();
    }
    
    public void setListener(SolverListener listener) {
        this.listener = listener;
    }
    
    /**
     * Resuelve el Sudoku usando coloración de grafos simple
     */
    public boolean resolver() {
        pasos = 0;
        historial.clear();
        return resolverRecursivo();
    }
    
    /**
     * ALGORITMO PRINCIPAL:
     * Búsqueda recursiva simple con grafos
     */
    private boolean resolverRecursivo() {
        pasos++;
        
        // 1. Buscar siguiente nodo vacío usando criterio de grafos
        Node nodo = buscarNodoConMenosOpciones();
        
        if (nodo == null) {
            return true;  // ¡Todos los nodos están asignados!
        }
        
        // 2. Obtener valores posibles (1-9 que no están en vecinos)
        List<Integer> valoresPosibles = obtenerValoresPosibles(nodo);
        
        // 3. Probar cada valor posible
        for (int valor : valoresPosibles) {
            
            // Notificar que estamos probando
            if (listener != null) {
                listener.onProbe(nodo.row, nodo.col, valor);
            }
            
            // Asignar valor al nodo
            graph.asignarValor(nodo, valor);
            historial.add(new Movimiento(nodo, valor));
            
            // Recursión: intentar resolver el resto
            if (resolverRecursivo()) {
                // ¡Funcionó! Este valor es parte de la solución
                if (listener != null) {
                    listener.onSolution(nodo.row, nodo.col, valor);
                }
                return true;
            }
            
            // No funcionó, deshacer (BACKTRACK simple)
            if (listener != null) {
                listener.onBacktrack(nodo.row, nodo.col);
            }
            
            graph.desasignarValor(nodo);
            historial.remove(historial.size() - 1);
        }
        
        // Ningún valor funcionó en este nodo
        return false;
    }
    
    /**
     * HEURÍSTICA DE GRAFOS:
     * Busca el nodo vacío con MENOS OPCIONES VÁLIDAS
     * 
     * Esto es equivalente a buscar el nodo con más vecinos ya asignados
     * (mayor grado de restricción en el grafo)
     */
    private Node buscarNodoConMenosOpciones() {
        List<Node> nodosVacios = graph.getNodosVaciosOrdenados();
        
        if (nodosVacios.isEmpty()) {
            return null;
        }
        
        // Ordenar por número de opciones disponibles (ascendente)
        nodosVacios.sort((n1, n2) -> {
            int opciones1 = contarOpcionesDisponibles(n1);
            int opciones2 = contarOpcionesDisponibles(n2);
            return Integer.compare(opciones1, opciones2);
        });
        
        return nodosVacios.get(0);
    }
    
    /**
     * Cuenta cuántos valores del 1-9 son válidos para un nodo
     * Un valor es válido si ningún vecino lo tiene
     */
    private int contarOpcionesDisponibles(Node nodo) {
        int count = 0;
        for (int valor = 1; valor <= 9; valor++) {
            if (esValorValido(nodo, valor)) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Obtiene lista de valores posibles para un nodo
     * Verifica las aristas del grafo (vecinos)
     */
    private List<Integer> obtenerValoresPosibles(Node nodo) {
        List<Integer> valores = new ArrayList<>();
        
        for (int valor = 1; valor <= 9; valor++) {
            if (esValorValido(nodo, valor)) {
                valores.add(valor);
            }
        }
        
        // Ordenar por el que menos restringe a otros
        // (criterio de grafos: minimizar impacto en vecinos)
        valores.sort((v1, v2) -> {
            int impacto1 = calcularImpactoEnVecinos(nodo, v1);
            int impacto2 = calcularImpactoEnVecinos(nodo, v2);
            return Integer.compare(impacto1, impacto2);
        });
        
        return valores;
    }
    
    /**
     * VALIDACIÓN USANDO GRAFOS:
     * Verifica que ningún vecino (nodo conectado) tenga este valor
     */
    private boolean esValorValido(Node nodo, int valor) {
        // Recorrer todas las aristas del nodo (sus vecinos)
        for (Node vecino : nodo.vecinos) {
            if (vecino.valor == valor) {
                return false;  // Conflicto: vecino ya tiene este valor
            }
        }
        return true;
    }
    
    /**
     * Calcula cuántos vecinos perderían esta opción
     * (criterio de grafos: elegir valor que menos restrinja)
     */
    private int calcularImpactoEnVecinos(Node nodo, int valor) {
        int impacto = 0;
        
        for (Node vecino : nodo.vecinos) {
            if (vecino.valor == 0) {  // Solo vecinos vacíos
                // Ver si este valor está disponible para el vecino
                boolean disponible = true;
                for (Node vecinoDelVecino : vecino.vecinos) {
                    if (vecinoDelVecino.valor == valor && !vecinoDelVecino.equals(nodo)) {
                        disponible = false;
                        break;
                    }
                }
                if (disponible) {
                    impacto++;
                }
            }
        }
        
        return impacto;
    }
    
    public int getPasos() {
        return pasos;
    }
    
    /**
     * Imprime estadísticas de la resolución
     */
    public void imprimirEstadisticas() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║      ESTADÍSTICAS - GRAFOS             ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Algoritmo: Coloración de Grafos");
        System.out.println("Llamadas recursivas: " + pasos);
        System.out.println("Asignaciones realizadas: " + historial.size());
        System.out.println();
    }
}
