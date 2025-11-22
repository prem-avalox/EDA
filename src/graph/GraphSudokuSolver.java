package graph;

import graph.SudokuGraph.Node;
import java.util.*;

/**
 * 👤 INTEGRANTE B: Solver de Sudoku usando Coloración de Grafos
 * 
 * CONCEPTO CLAVE:
 * Sudoku como problema de Satisfacción de Restricciones (CSP) sobre grafos:
 * - Usa algoritmo de COLORACIÓN DE GRAFOS con backtracking
 * - Aplica heurísticas de CSP: MRV, Degree Heuristic, Forward Checking
 * - Propagación de restricciones (Arc Consistency)
 * 
 * ALGORITMOS:
 * 1. Backtracking con heurísticas CSP
 * 2. Forward Checking (FC) - Poda de dominios
 * 3. Arc Consistency (AC-3) - Propagación de restricciones
 * 4. Minimum Remaining Values (MRV) - Elegir variable más restringida
 * 
 * VENTAJA SOBRE BACKTRACKING SIMPLE:
 * - Más eficiente por heurísticas inteligentes
 * - Detecta inconsistencias temprano
 * - Reduce el espacio de búsqueda
 */
public class GraphSudokuSolver {
    
    private SudokuGraph graph;
    private int pasos;
    private boolean usarForwardChecking;
    private boolean usarArcConsistency;
    
    // Para visualización
    public interface SolverListener {
        void onProbe(int row, int col, int value);
        void onBacktrack(int row, int col);
        void onSolution(int row, int col, int value);
    }
    
    private SolverListener listener;
    
    public GraphSudokuSolver(SudokuGraph graph) {
        this.graph = graph;
        this.pasos = 0;
        this.usarForwardChecking = true;
        this.usarArcConsistency = true;
    }
    
    public void setListener(SolverListener listener) {
        this.listener = listener;
    }
    
    public void setUsarForwardChecking(boolean usar) {
        this.usarForwardChecking = usar;
    }
    
    public void setUsarArcConsistency(boolean usar) {
        this.usarArcConsistency = usar;
    }
    
    /**
     * Resuelve el Sudoku usando coloración de grafos
     */
    public boolean resolver() {
        pasos = 0;
        
        // Aplicar AC-3 inicial si está habilitado
        if (usarArcConsistency) {
            if (!aplicarAC3()) {
                return false;  // Inconsistencia detectada
            }
        }
        
        return resolverConCSP();
    }
    
    /**
     * Algoritmo de backtracking con heurísticas CSP
     */
    private boolean resolverConCSP() {
        pasos++;
        
        // 1. Seleccionar variable (nodo) no asignado
        Node nodo = seleccionarVariable();
        
        if (nodo == null) {
            return true;  // Todas las variables asignadas - ¡SOLUCIÓN!
        }
        
        // 2. Ordenar valores del dominio (Least Constraining Value)
        List<Integer> valores = ordenarDominio(nodo);
        
        // 3. Probar cada valor
        for (int valor : valores) {
            if (graph.esConsistente(nodo, valor)) {
                // Asignar valor
                graph.asignarValor(nodo, valor);
                
                if (listener != null) {
                    listener.onProbe(nodo.row, nodo.col, valor);
                }
                
                // Forward Checking: guardar y actualizar dominios
                Map<Node, Set<Integer>> dominiosGuardados = null;
                if (usarForwardChecking) {
                    dominiosGuardados = guardarDominios(nodo.vecinos);
                    actualizarDominios(nodo, valor);
                }
                
                // Verificar si Forward Checking detecta inconsistencia
                if (!usarForwardChecking || !hayDominioVacio()) {
                    // Recursión
                    if (resolverConCSP()) {
                        if (listener != null) {
                            listener.onSolution(nodo.row, nodo.col, valor);
                        }
                        return true;
                    }
                }
                
                // BACKTRACK
                if (listener != null) {
                    listener.onBacktrack(nodo.row, nodo.col);
                }
                
                graph.desasignarValor(nodo);
                
                // Restaurar dominios
                if (usarForwardChecking && dominiosGuardados != null) {
                    restaurarDominios(dominiosGuardados);
                }
            }
        }
        
        return false;  // No hay solución con este camino
    }
    
    /**
     * MRV (Minimum Remaining Values): Seleccionar variable más restringida
     */
    private Node seleccionarVariable() {
        List<Node> nodosVacios = graph.getNodosVaciosOrdenados();
        
        if (nodosVacios.isEmpty()) {
            return null;
        }
        
        // MRV: elegir nodo con menor dominio
        Node mejorNodo = nodosVacios.get(0);
        int menorDominio = mejorNodo.dominioDisponible.size();
        
        // Degree Heuristic como desempate
        for (Node nodo : nodosVacios) {
            int tamanioDominio = nodo.dominioDisponible.size();
            if (tamanioDominio < menorDominio) {
                menorDominio = tamanioDominio;
                mejorNodo = nodo;
            } else if (tamanioDominio == menorDominio) {
                // Desempate: elegir nodo con más vecinos no asignados
                if (contarVecinosNoAsignados(nodo) > contarVecinosNoAsignados(mejorNodo)) {
                    mejorNodo = nodo;
                }
            }
        }
        
        return mejorNodo;
    }
    
    /**
     * LCV (Least Constraining Value): Ordenar dominio por valores menos restrictivos
     */
    private List<Integer> ordenarDominio(Node nodo) {
        List<Integer> valores = new ArrayList<>(nodo.dominioDisponible);
        
        // Ordenar por cuántos vecinos afecta cada valor (menos = mejor)
        valores.sort((v1, v2) -> {
            int restricciones1 = contarRestriccionesImpuestas(nodo, v1);
            int restricciones2 = contarRestriccionesImpuestas(nodo, v2);
            return Integer.compare(restricciones1, restricciones2);
        });
        
        return valores;
    }
    
    /**
     * Forward Checking: Actualizar dominios de vecinos
     */
    private void actualizarDominios(Node nodo, int valor) {
        for (Node vecino : nodo.vecinos) {
            if (vecino.valor == 0) {  // Solo vecinos no asignados
                vecino.dominioDisponible.remove(valor);
            }
        }
    }
    
    /**
     * Verifica si algún nodo no asignado tiene dominio vacío
     */
    private boolean hayDominioVacio() {
        for (Node nodo : graph.getNodosVaciosOrdenados()) {
            if (nodo.dominioDisponible.isEmpty()) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * AC-3 (Arc Consistency 3): Propagación de restricciones
     */
    private boolean aplicarAC3() {
        Queue<Arc> cola = new LinkedList<>();
        
        // Inicializar cola con todos los arcos
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Node nodo = graph.getNodo(i, j);
                if (nodo.valor == 0) {
                    for (Node vecino : nodo.vecinos) {
                        if (vecino.valor == 0) {
                            cola.offer(new Arc(nodo, vecino));
                        }
                    }
                }
            }
        }
        
        // Procesar arcos
        while (!cola.isEmpty()) {
            Arc arc = cola.poll();
            if (revisarArco(arc.from, arc.to)) {
                if (arc.from.dominioDisponible.isEmpty()) {
                    return false;  // Inconsistencia detectada
                }
                
                // Agregar arcos vecinos a la cola
                for (Node vecino : arc.from.vecinos) {
                    if (vecino.valor == 0 && !vecino.equals(arc.to)) {
                        cola.offer(new Arc(vecino, arc.from));
                    }
                }
            }
        }
        
        return true;
    }
    
    /**
     * Revisa un arco y elimina valores inconsistentes
     */
    private boolean revisarArco(Node from, Node to) {
        boolean removido = false;
        Iterator<Integer> it = from.dominioDisponible.iterator();
        
        while (it.hasNext()) {
            int valor = it.next();
            
            // Si 'to' solo puede tener este valor, removemos de 'from'
            if (to.dominioDisponible.size() == 1 && 
                to.dominioDisponible.contains(valor)) {
                it.remove();
                removido = true;
            }
        }
        
        return removido;
    }
    
    private int contarVecinosNoAsignados(Node nodo) {
        return (int) nodo.vecinos.stream()
            .filter(v -> v.valor == 0)
            .count();
    }
    
    private int contarRestriccionesImpuestas(Node nodo, int valor) {
        int count = 0;
        for (Node vecino : nodo.vecinos) {
            if (vecino.valor == 0 && vecino.dominioDisponible.contains(valor)) {
                count++;
            }
        }
        return count;
    }
    
    private Map<Node, Set<Integer>> guardarDominios(Set<Node> nodos) {
        Map<Node, Set<Integer>> guardado = new HashMap<>();
        for (Node nodo : nodos) {
            if (nodo.valor == 0) {
                guardado.put(nodo, new HashSet<>(nodo.dominioDisponible));
            }
        }
        return guardado;
    }
    
    private void restaurarDominios(Map<Node, Set<Integer>> guardado) {
        for (Map.Entry<Node, Set<Integer>> entry : guardado.entrySet()) {
            entry.getKey().dominioDisponible.clear();
            entry.getKey().dominioDisponible.addAll(entry.getValue());
        }
    }
    
    public int getPasos() {
        return pasos;
    }
    
    /**
     * Clase auxiliar para representar un arco en AC-3
     */
    private static class Arc {
        Node from;
        Node to;
        
        Arc(Node from, Node to) {
            this.from = from;
            this.to = to;
        }
    }
    
    /**
     * Imprime estadísticas del solver
     */
    public void imprimirEstadisticas() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   ESTADÍSTICAS DEL SOLVER (GRAFOS)    ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Algoritmo: Coloración de Grafos + CSP");
        System.out.println("Pasos ejecutados: " + pasos);
        System.out.println("Forward Checking: " + (usarForwardChecking ? "SÍ" : "NO"));
        System.out.println("Arc Consistency: " + (usarArcConsistency ? "SÍ" : "NO"));
        System.out.println();
    }
}
