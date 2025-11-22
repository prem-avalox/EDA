package graph;

import model.SudokuBoard;
import java.util.*;

/**
 * 👤 INTEGRANTE A: Representación del Sudoku como Grafo
 * 
 * CONCEPTO CLAVE:
 * El Sudoku se modela como un problema de COLORACIÓN DE GRAFOS:
 * - Cada celda es un NODO
 * - Dos nodos están conectados (ARISTA) si están en la misma fila, columna o subcuadro 3×3
 * - Los números 1-9 son "COLORES"
 * - Resolver Sudoku = Asignar colores (números) donde nodos conectados tengan colores diferentes
 * 
 * ESTRUCTURA:
 * - 81 nodos (9×9 celdas)
 * - Cada nodo tiene hasta 20 vecinos (8 en fila + 8 en columna + 4 en subcuadro)
 * - Lista de adyacencia para representar conexiones
 */
public class SudokuGraph {
    
    public static class Node {
        int row;
        int col;
        int valor;  // 0 = vacío, 1-9 = asignado
        boolean fijo;  // true si es una pista inicial
        Set<Node> vecinos;  // Nodos conectados (misma fila/col/subcuadro)
        Set<Integer> dominioDisponible;  // Valores posibles (1-9 inicialmente)
        
        public Node(int row, int col) {
            this.row = row;
            this.col = col;
            this.valor = 0;
            this.fijo = false;
            this.vecinos = new HashSet<>();
            this.dominioDisponible = new HashSet<>();
            for (int i = 1; i <= 9; i++) {
                dominioDisponible.add(i);
            }
        }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Node)) return false;
            Node node = (Node) o;
            return row == node.row && col == node.col;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(row, col);
        }
        
        @Override
        public String toString() {
            return String.format("N(%d,%d)=%d", row, col, valor);
        }
    }
    
    private Node[][] nodos;  // Matriz de nodos para acceso rápido
    private List<Node> nodosVacios;  // Lista de nodos sin asignar
    private Map<String, List<Node>> restricciones;  // Grupos de restricción
    
    public SudokuGraph() {
        nodos = new Node[9][9];
        nodosVacios = new ArrayList<>();
        restricciones = new HashMap<>();
        inicializarGrafo();
    }
    
    /**
     * Inicializa el grafo creando nodos y aristas
     */
    private void inicializarGrafo() {
        // 1. Crear todos los nodos
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                nodos[i][j] = new Node(i, j);
            }
        }
        
        // 2. Crear aristas (conexiones)
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                conectarVecinos(i, j);
            }
        }
        
        // 3. Crear grupos de restricción para visualización
        crearGruposRestriccion();
    }
    
    /**
     * Conecta un nodo con todos sus vecinos (misma fila, columna y subcuadro)
     */
    private void conectarVecinos(int row, int col) {
        Node nodoActual = nodos[row][col];
        
        // Conectar con nodos de la misma fila
        for (int c = 0; c < 9; c++) {
            if (c != col) {
                nodoActual.vecinos.add(nodos[row][c]);
            }
        }
        
        // Conectar con nodos de la misma columna
        for (int r = 0; r < 9; r++) {
            if (r != row) {
                nodoActual.vecinos.add(nodos[r][col]);
            }
        }
        
        // Conectar con nodos del mismo subcuadro 3×3
        int subcuadroRow = (row / 3) * 3;
        int subcuadroCol = (col / 3) * 3;
        for (int r = subcuadroRow; r < subcuadroRow + 3; r++) {
            for (int c = subcuadroCol; c < subcuadroCol + 3; c++) {
                if (r != row || c != col) {
                    nodoActual.vecinos.add(nodos[r][c]);
                }
            }
        }
    }
    
    /**
     * Carga un tablero de Sudoku en el grafo
     */
    public void cargarTablero(SudokuBoard board) {
        nodosVacios.clear();
        
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int valor = board.getCell(i, j);
                Node nodo = nodos[i][j];
                
                if (valor != 0) {
                    // Nodo con valor fijo (pista)
                    nodo.valor = valor;
                    nodo.fijo = true;
                    nodo.dominioDisponible.clear();
                    nodo.dominioDisponible.add(valor);
                    
                    // Actualizar dominios de vecinos
                    for (Node vecino : nodo.vecinos) {
                        vecino.dominioDisponible.remove(valor);
                    }
                } else {
                    // Nodo vacío
                    nodo.valor = 0;
                    nodo.fijo = false;
                    nodosVacios.add(nodo);
                }
            }
        }
    }
    
    /**
     * Convierte el grafo de vuelta a un tablero
     */
    public void guardarEnTablero(SudokuBoard board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                board.setCell(i, j, nodos[i][j].valor);
            }
        }
    }
    
    /**
     * Obtiene un nodo específico
     */
    public Node getNodo(int row, int col) {
        return nodos[row][col];
    }
    
    /**
     * Obtiene lista de nodos vacíos ordenados por dominio más restrictivo (MRV)
     */
    public List<Node> getNodosVaciosOrdenados() {
        List<Node> lista = new ArrayList<>(nodosVacios);
        // Ordenar por MRV (Minimum Remaining Values) - heurística de CSP
        lista.sort(Comparator.comparingInt(n -> n.dominioDisponible.size()));
        return lista;
    }
    
    /**
     * Verifica si una asignación es consistente
     */
    public boolean esConsistente(Node nodo, int valor) {
        // Verificar que ningún vecino tenga el mismo valor
        for (Node vecino : nodo.vecinos) {
            if (vecino.valor == valor) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Asigna un valor a un nodo
     */
    public void asignarValor(Node nodo, int valor) {
        nodo.valor = valor;
        nodosVacios.remove(nodo);
    }
    
    /**
     * Desasigna un valor de un nodo (backtrack)
     */
    public void desasignarValor(Node nodo) {
        nodo.valor = 0;
        if (!nodosVacios.contains(nodo)) {
            nodosVacios.add(nodo);
        }
    }
    
    /**
     * Obtiene el número de aristas del grafo
     */
    public int getNumeroAristas() {
        int total = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                total += nodos[i][j].vecinos.size();
            }
        }
        return total / 2;  // Cada arista se cuenta dos veces
    }
    
    /**
     * Obtiene el grado (número de vecinos) de un nodo
     */
    public int getGrado(int row, int col) {
        return nodos[row][col].vecinos.size();
    }
    
    /**
     * Crea grupos de restricción para análisis
     */
    private void crearGruposRestriccion() {
        // Filas
        for (int i = 0; i < 9; i++) {
            List<Node> fila = new ArrayList<>();
            for (int j = 0; j < 9; j++) {
                fila.add(nodos[i][j]);
            }
            restricciones.put("fila_" + i, fila);
        }
        
        // Columnas
        for (int j = 0; j < 9; j++) {
            List<Node> columna = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                columna.add(nodos[i][j]);
            }
            restricciones.put("col_" + j, columna);
        }
        
        // Subcuadros 3×3
        for (int sr = 0; sr < 3; sr++) {
            for (int sc = 0; sc < 3; sc++) {
                List<Node> subcuadro = new ArrayList<>();
                for (int r = sr * 3; r < sr * 3 + 3; r++) {
                    for (int c = sc * 3; c < sc * 3 + 3; c++) {
                        subcuadro.add(nodos[r][c]);
                    }
                }
                restricciones.put("subcuadro_" + sr + "_" + sc, subcuadro);
            }
        }
    }
    
    /**
     * Imprime información del grafo
     */
    public void imprimirInfo() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║      GRAFO DE SUDOKU - INFORMACIÓN    ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Número de nodos: 81");
        System.out.println("Número de aristas: " + getNumeroAristas());
        System.out.println("Nodos vacíos: " + nodosVacios.size());
        System.out.println("Nodos asignados: " + (81 - nodosVacios.size()));
        System.out.println("\nGrados de nodos:");
        System.out.println("  - Nodo esquina: " + getGrado(0, 0) + " vecinos");
        System.out.println("  - Nodo borde: " + getGrado(0, 4) + " vecinos");
        System.out.println("  - Nodo centro: " + getGrado(4, 4) + " vecinos");
        System.out.println("\nGrupos de restricción: " + restricciones.size());
        System.out.println("  - 9 filas, 9 columnas, 9 subcuadros 3×3");
        System.out.println();
    }
    
    /**
     * Visualiza el grafo como matriz de adyacencia (simplificado)
     */
    public void visualizarConexiones(int row, int col) {
        Node nodo = nodos[row][col];
        System.out.println("\nConexiones del nodo (" + row + "," + col + "):");
        System.out.println("  Vecinos en fila " + row + ": " + 
            contarVecinosFila(nodo) + " nodos");
        System.out.println("  Vecinos en columna " + col + ": " + 
            contarVecinosColumna(nodo) + " nodos");
        System.out.println("  Vecinos en subcuadro: " + 
            contarVecinosSubcuadro(nodo) + " nodos");
        System.out.println("  Total de vecinos: " + nodo.vecinos.size());
    }
    
    private int contarVecinosFila(Node nodo) {
        return (int) nodo.vecinos.stream()
            .filter(v -> v.row == nodo.row)
            .count();
    }
    
    private int contarVecinosColumna(Node nodo) {
        return (int) nodo.vecinos.stream()
            .filter(v -> v.col == nodo.col)
            .count();
    }
    
    private int contarVecinosSubcuadro(Node nodo) {
        return (int) nodo.vecinos.stream()
            .filter(v -> v.row / 3 == nodo.row / 3 && v.col / 3 == nodo.col / 3)
            .count();
    }
}
