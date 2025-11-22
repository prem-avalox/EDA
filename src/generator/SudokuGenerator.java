package generator;

import model.SudokuBoard;
import solver.SudokuSolver;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 👤 INTEGRANTE B: Generador y Gestor de Dificultad
 * 
 * Esta clase genera tableros de Sudoku válidos con solución única.
 * Usa el SudokuSolver del Integrante A.
 * 
 * CONCEPTOS CLAVE PARA LA EXPOSICIÓN:
 * - Generación: Crear un tablero completo válido
 * - Vaciado controlado: Eliminar números manteniendo solución única
 * - Validación de unicidad: Garantizar que solo hay UNA solución
 * - Niveles de dificultad: Controlados por cantidad de pistas
 * 
 * ALGORITMO:
 * 1. Generar un tablero completo válido
 * 2. Eliminar números aleatoriamente
 * 3. Verificar que sigue teniendo solución única
 * 4. Si tiene múltiples soluciones, devolver el número
 * 
 * @author Integrante B - Estructura de Datos 2
 */
public class SudokuGenerator {
    
    private Random random;
    private SudokuBoard board;
    
    /**
     * Niveles de dificultad basados en cantidad de pistas (números iniciales)
     */
    public enum Difficulty {
        FACIL(40, 45),      // 40-45 pistas (más fácil)
        MEDIO(30, 35),      // 30-35 pistas
        DIFICIL(25, 28);    // 25-28 pistas (más difícil)
        
        private int minClues;
        private int maxClues;
        
        Difficulty(int minClues, int maxClues) {
            this.minClues = minClues;
            this.maxClues = maxClues;
        }
        
        public int getMinClues() { return minClues; }
        public int getMaxClues() { return maxClues; }
    }
    
    /**
     * Constructor
     */
    public SudokuGenerator() {
        this.random = new Random();
        this.board = new SudokuBoard();
    }
    
    /**
     * Constructor con semilla (para testing reproducible)
     * @param seed Semilla para el generador aleatorio
     */
    public SudokuGenerator(long seed) {
        this.random = new Random(seed);
        this.board = new SudokuBoard();
    }
    
    /**
     * MÉTODO PRINCIPAL: Genera un tablero de Sudoku con dificultad especificada
     * 
     * PASOS:
     * 1. Generar un tablero completo válido
     * 2. Calcular cuántos números eliminar según la dificultad
     * 3. Eliminar números aleatoriamente manteniendo unicidad
     * 4. Marcar las celdas restantes como fijas
     * 
     * @param difficulty Nivel de dificultad (FACIL, MEDIO, DIFICIL)
     * @return Tablero generado con solución única
     */
    public SudokuBoard generate(Difficulty difficulty) {
        // PASO 1: Generar un tablero completo válido
        board.clear();
        fillBoard();
        
        // PASO 2: Calcular cuántas pistas dejar
        int targetClues = difficulty.getMinClues() + 
                         random.nextInt(difficulty.getMaxClues() - difficulty.getMinClues() + 1);
        int cellsToRemove = (SudokuBoard.SIZE * SudokuBoard.SIZE) - targetClues;
        
        // PASO 3: Eliminar números manteniendo unicidad
        removeNumbers(cellsToRemove);
        
        // PASO 4: Marcar celdas restantes como fijas
        markFixedCells();
        
        return board;
    }
    
    /**
     * PASO 1: Genera un tablero completo válido
     * 
     * ESTRATEGIA:
     * - Llenar la diagonal principal primero (3 subcuadrículas independientes)
     * - Usar el solver para completar el resto
     * 
     * Esta estrategia es más eficiente que intentar llenar todo aleatoriamente.
     */
    private void fillBoard() {
        // Llenar las 3 subcuadrículas de la diagonal (no se afectan entre sí)
        fillDiagonal();
        
        // Usar el solver para completar el resto
        SudokuSolver solver = new SudokuSolver(board);
        solver.solve();
    }
    
    /**
     * Llena las 3 subcuadrículas de la diagonal principal
     * Estas subcuadrículas no se afectan entre sí, así que podemos llenarlas
     * aleatoriamente sin preocuparnos por conflictos.
     */
    private void fillDiagonal() {
        for (int i = 0; i < SudokuBoard.SIZE; i += SudokuBoard.SUBGRID_SIZE) {
            fillSubgrid(i, i);
        }
    }
    
    /**
     * Llena una subcuadrícula 3×3 con números aleatorios únicos
     * @param rowStart Fila inicial de la subcuadrícula
     * @param colStart Columna inicial de la subcuadrícula
     */
    private void fillSubgrid(int rowStart, int colStart) {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            numbers.add(i);
        }
        Collections.shuffle(numbers, random);
        
        int index = 0;
        for (int r = 0; r < SudokuBoard.SUBGRID_SIZE; r++) {
            for (int c = 0; c < SudokuBoard.SUBGRID_SIZE; c++) {
                board.setCell(rowStart + r, colStart + c, numbers.get(index++));
            }
        }
    }
    
    /**
     * PASO 3: Elimina números del tablero manteniendo solución única
     * 
     * ALGORITMO CLAVE (Para la exposición):
     * 1. Crear lista de todas las posiciones
     * 2. Barajar aleatoriamente
     * 3. Para cada posición:
     *    a. Guardar el valor original
     *    b. Eliminar el número
     *    c. Verificar que sigue teniendo solución única
     *    d. Si tiene múltiples soluciones, restaurar el número
     * 
     * CONCEPTO IMPORTANTE: Validación de Unicidad
     * Un Sudoku válido debe tener EXACTAMENTE UNA solución.
     * 
     * @param count Cantidad de números a eliminar
     */
    private void removeNumbers(int count) {
        // Crear lista de todas las posiciones (81 celdas)
        List<int[]> positions = new ArrayList<>();
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                positions.add(new int[]{row, col});
            }
        }
        
        // Barajar aleatoriamente para eliminar en orden aleatorio
        Collections.shuffle(positions, random);
        
        int removed = 0;
        for (int[] pos : positions) {
            if (removed >= count) {
                break;
            }
            
            int row = pos[0];
            int col = pos[1];
            int backup = board.getCell(row, col);
            
            // Intentar eliminar este número
            board.setCell(row, col, SudokuBoard.EMPTY);
            
            // CRÍTICO: Verificar que sigue teniendo solución única
            if (hasUniqueSolution()) {
                removed++; // ¡Éxito! Podemos eliminar este número
            } else {
                // Tiene múltiples soluciones o ninguna, restaurar
                board.setCell(row, col, backup);
            }
        }
    }
    
    /**
     * VALIDACIÓN DE UNICIDAD (Concepto clave para la exposición)
     * 
     * Verifica si el tablero tiene exactamente UNA solución.
     * 
     * ESTRATEGIA:
     * - Intentar resolver el tablero dos veces con diferentes estrategias
     * - Si ambas soluciones son iguales, es única
     * - Si son diferentes, hay múltiples soluciones
     * 
     * ALTERNATIVA MÁS ROBUSTA (implementada aquí):
     * - Contar cuántas soluciones existen (máximo 2)
     * - Si hay exactamente 1, es única
     * 
     * @return true si tiene solución única, false en otro caso
     */
    private boolean hasUniqueSolution() {
        SudokuBoard copy = board.copy();
        return countSolutions(copy, 2) == 1;
    }
    
    /**
     * Cuenta el número de soluciones posibles (hasta un límite)
     * 
     * Similar al solver, pero en lugar de detenerse al encontrar una solución,
     * continúa buscando más.
     * 
     * @param testBoard Tablero a probar
     * @param limit Límite de soluciones a buscar (optimización)
     * @return Número de soluciones encontradas
     */
    private int countSolutions(SudokuBoard testBoard, int limit) {
        return countSolutionsRecursive(testBoard, limit, 0);
    }
    
    /**
     * Método recursivo para contar soluciones
     * Modificación del algoritmo de backtracking para contar en lugar de resolver
     */
    private int countSolutionsRecursive(SudokuBoard testBoard, int limit, int count) {
        // Si ya encontramos suficientes soluciones, parar
        if (count >= limit) {
            return count;
        }
        
        // Buscar celda vacía
        int[] emptyCell = findEmptyCell(testBoard);
        
        // Caso base: Tablero completo = encontramos una solución
        if (emptyCell == null) {
            return count + 1;
        }
        
        int row = emptyCell[0];
        int col = emptyCell[1];
        
        // Probar cada número
        for (int num = 1; num <= 9; num++) {
            if (isValid(testBoard, row, col, num)) {
                testBoard.setCell(row, col, num);
                
                // Recursión: contar soluciones con este número
                count = countSolutionsRecursive(testBoard, limit, count);
                
                // Backtrack
                testBoard.setCell(row, col, SudokuBoard.EMPTY);
                
                // Optimización: si ya encontramos múltiples, parar
                if (count >= limit) {
                    return count;
                }
            }
        }
        
        return count;
    }
    
    /**
     * Busca una celda vacía (similar al solver)
     */
    private int[] findEmptyCell(SudokuBoard testBoard) {
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                if (testBoard.getCell(row, col) == SudokuBoard.EMPTY) {
                    return new int[]{row, col};
                }
            }
        }
        return null;
    }
    
    /**
     * Valida si un número puede ir en una posición (similar al solver)
     */
    private boolean isValid(SudokuBoard testBoard, int row, int col, int num) {
        // Verificar fila
        for (int c = 0; c < SudokuBoard.SIZE; c++) {
            if (testBoard.getCell(row, c) == num) {
                return false;
            }
        }
        
        // Verificar columna
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            if (testBoard.getCell(r, col) == num) {
                return false;
            }
        }
        
        // Verificar subcuadrícula
        int subgridRowStart = (row / SudokuBoard.SUBGRID_SIZE) * SudokuBoard.SUBGRID_SIZE;
        int subgridColStart = (col / SudokuBoard.SUBGRID_SIZE) * SudokuBoard.SUBGRID_SIZE;
        
        for (int r = subgridRowStart; r < subgridRowStart + SudokuBoard.SUBGRID_SIZE; r++) {
            for (int c = subgridColStart; c < subgridColStart + SudokuBoard.SUBGRID_SIZE; c++) {
                if (testBoard.getCell(r, c) == num) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Marca todas las celdas no vacías como fijas
     */
    private void markFixedCells() {
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int col = 0; col < SudokuBoard.SIZE; col++) {
                if (board.getCell(row, col) != SudokuBoard.EMPTY) {
                    board.setFixed(row, col, true);
                }
            }
        }
    }
    
    /**
     * Obtiene el tablero generado
     */
    public SudokuBoard getBoard() {
        return board;
    }
}
