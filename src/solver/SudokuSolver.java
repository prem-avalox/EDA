package solver;

import model.SudokuBoard;

/**
 * 👤 INTEGRANTE A: Motor de Resolución (Backtracking)
 * 
 * Esta clase implementa el algoritmo de BACKTRACKING para resolver Sudoku.
 * Es el "cerebro" del proyecto.
 * 
 * CONCEPTOS CLAVE PARA LA EXPOSICIÓN:
 * - Recursividad: La función se llama a sí misma
 * - Backtracking: Si llega a un callejón sin salida, retrocede
 * - Complejidad: Peor caso O(9^n) donde n = celdas vacías, pero poda el árbol
 * - Stack: Cada llamada recursiva se apila en memoria
 * 
 * @author Integrante A - Estructura de Datos 2
 */
public class SudokuSolver {
    
    private SudokuBoard board;
    private SolverListener listener; // Para notificar a la GUI (Integrante C)
    private int steps; // Contador de pasos para análisis
    
    /**
     * Constructor
     * @param board Tablero a resolver
     */
    public SudokuSolver(SudokuBoard board) {
        this.board = board;
        this.steps = 0;
    }
    
    /**
     * Establece un listener para visualización (usado por Integrante C)
     * @param listener Objeto que escucha los cambios
     */
    public void setListener(SolverListener listener) {
        this.listener = listener;
    }
    
    /**
     * MÉTODO PRINCIPAL: Resuelve el Sudoku usando Backtracking
     * 
     * ALGORITMO:
     * 1. Buscar una celda vacía
     * 2. Si no hay celdas vacías, el tablero está resuelto ✓
     * 3. Para cada número del 1 al 9:
     *    a. Si el número es válido en esa posición:
     *       - Colocarlo
     *       - Intentar resolver el resto (recursión)
     *       - Si funciona, return true
     *       - Si no funciona, quitar el número (BACKTRACK)
     * 4. Si ningún número funciona, return false
     * 
     * @return true si se resolvió, false si no tiene solución
     */
    public boolean solve() {
        return solveRecursive();
    }
    
    /**
     * Método recursivo de backtracking
     * ESTE ES EL CORAZÓN DEL ALGORITMO
     */
    private boolean solveRecursive() {
        steps++; // Contar pasos para análisis de complejidad
        
        // PASO 1: Buscar la siguiente celda vacía
        int[] emptyCell = findEmptyCell();
        
        // CASO BASE: No hay más celdas vacías = Sudoku resuelto
        if (emptyCell == null) {
            return true;
        }
        
        int row = emptyCell[0];
        int col = emptyCell[1];
        
        // PASO 2: Probar números del 1 al 9
        for (int num = 1; num <= 9; num++) {
            
            // PASO 3: Verificar si el número es válido
            if (isValid(row, col, num)) {
                
                // PASO 4: Colocar el número (tentativo)
                board.setCell(row, col, num);
                
                // Notificar a la GUI (para visualización)
                if (listener != null) {
                    listener.onCellChanged(row, col, num, true);
                }
                
                // PASO 5: RECURSIÓN - Intentar resolver el resto
                if (solveRecursive()) {
                    return true; // ¡Éxito! Este camino funciona
                }
                
                // PASO 6: BACKTRACKING - Este camino no funcionó, retroceder
                board.setCell(row, col, SudokuBoard.EMPTY);
                
                // Notificar a la GUI (para visualización del backtracking)
                if (listener != null) {
                    listener.onCellChanged(row, col, SudokuBoard.EMPTY, false);
                }
            }
        }
        
        // Si ningún número funcionó, retroceder más
        return false;
    }
    
    /**
     * VALIDACIÓN: Verifica si un número puede ir en una posición
     * 
     * Debe cumplir 3 reglas:
     * 1. No estar en la misma fila
     * 2. No estar en la misma columna
     * 3. No estar en la misma subcuadrícula 3×3
     * 
     * @param row Fila (0-8)
     * @param col Columna (0-8)
     * @param num Número a validar (1-9)
     * @return true si es válido colocar el número
     */
    public boolean isValid(int row, int col, int num) {
        // Regla 1: Verificar fila
        for (int c = 0; c < SudokuBoard.SIZE; c++) {
            if (board.getCell(row, c) == num) {
                return false;
            }
        }
        
        // Regla 2: Verificar columna
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            if (board.getCell(r, col) == num) {
                return false;
            }
        }
        
        // Regla 3: Verificar subcuadrícula 3×3
        int subgridRowStart = (row / SudokuBoard.SUBGRID_SIZE) * SudokuBoard.SUBGRID_SIZE;
        int subgridColStart = (col / SudokuBoard.SUBGRID_SIZE) * SudokuBoard.SUBGRID_SIZE;
        
        for (int r = subgridRowStart; r < subgridRowStart + SudokuBoard.SUBGRID_SIZE; r++) {
            for (int c = subgridColStart; c < subgridColStart + SudokuBoard.SUBGRID_SIZE; c++) {
                if (board.getCell(r, c) == num) {
                    return false;
                }
            }
        }
        
        return true; // El número es válido
    }
    
    /**
     * Busca la siguiente celda vacía en el tablero
     * 
     * MEJORA OPCIONAL (HEURÍSTICA MRV):
     * En lugar de buscar secuencialmente, podría buscar la celda
     * con menos opciones posibles (Minimum Remaining Values).
     * Esto reduce drásticamente el tiempo de ejecución.
     * 
     * @return Array [fila, columna] o null si no hay celdas vacías
     */
    private int[] findEmptyCell() {
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                if (board.getCell(row, col) == SudokuBoard.EMPTY) {
                    return new int[]{row, col};
                }
            }
        }
        return null; // No hay celdas vacías
    }
    
    /**
     * HEURÍSTICA MRV (Minimum Remaining Values) - OPCIONAL
     * Encuentra la celda vacía con menos opciones posibles
     * Esto mejora SIGNIFICATIVAMENTE el rendimiento
     * 
     * @return Array [fila, columna] de la celda con menos opciones, o null
     */
    private int[] findEmptyCellMRV() {
        int minOptions = 10; // Más de 9 para inicializar
        int[] bestCell = null;
        
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                if (board.getCell(row, col) == SudokuBoard.EMPTY) {
                    int options = countValidOptions(row, col);
                    if (options < minOptions) {
                        minOptions = options;
                        bestCell = new int[]{row, col};
                    }
                }
            }
        }
        return bestCell;
    }
    
    /**
     * Cuenta cuántos números válidos puede tener una celda
     * Usado por la heurística MRV
     */
    private int countValidOptions(int row, int col) {
        int count = 0;
        for (int num = 1; num <= 9; num++) {
            if (isValid(row, col, num)) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Obtiene el número de pasos que tomó resolver
     * Útil para análisis de complejidad
     */
    public int getSteps() {
        return steps;
    }
    
    /**
     * Resetea el contador de pasos
     */
    public void resetSteps() {
        steps = 0;
    }
    
    /**
     * Interface para notificar cambios a la GUI (Integrante C)
     */
    public interface SolverListener {
        /**
         * Se llama cada vez que una celda cambia
         * @param row Fila
         * @param col Columna
         * @param value Nuevo valor
         * @param isForward true si avanza, false si hace backtrack
         */
        void onCellChanged(int row, int col, int value, boolean isForward);
    }
}
