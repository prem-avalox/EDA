package model;

/**
 * Clase compartida por los 3 integrantes
 * Representa el tablero de Sudoku 9x9
 * 
 * @author Equipo IBIM - Estructura de Datos 2
 */
public class SudokuBoard {
    public static final int SIZE = 9;
    public static final int SUBGRID_SIZE = 3;
    public static final int EMPTY = 0;
    
    private int[][] board;
    private boolean[][] isFixed; // Marca las celdas originales (no modificables)
    
    /**
     * Constructor: Crea un tablero vacío
     */
    public SudokuBoard() {
        board = new int[SIZE][SIZE];
        isFixed = new boolean[SIZE][SIZE];
    }
    
    /**
     * Constructor: Crea un tablero a partir de una matriz existente
     * @param board Matriz 9x9 con el tablero inicial
     */
    public SudokuBoard(int[][] board) {
        this.board = new int[SIZE][SIZE];
        this.isFixed = new boolean[SIZE][SIZE];
        
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                this.board[i][j] = board[i][j];
                this.isFixed[i][j] = (board[i][j] != EMPTY);
            }
        }
    }
    
    /**
     * Obtiene el valor de una celda
     * @param row Fila (0-8)
     * @param col Columna (0-8)
     * @return Valor de la celda (0-9, donde 0 es vacío)
     */
    public int getCell(int row, int col) {
        return board[row][col];
    }
    
    /**
     * Establece el valor de una celda
     * @param row Fila (0-8)
     * @param col Columna (0-8)
     * @param value Valor a colocar (0-9)
     */
    public void setCell(int row, int col, int value) {
        board[row][col] = value;
    }
    
    /**
     * Verifica si una celda es fija (parte del tablero original)
     * @param row Fila (0-8)
     * @param col Columna (0-8)
     * @return true si la celda es fija, false si es modificable
     */
    public boolean isFixed(int row, int col) {
        return isFixed[row][col];
    }
    
    /**
     * Marca una celda como fija
     * @param row Fila (0-8)
     * @param col Columna (0-8)
     * @param fixed true para marcar como fija
     */
    public void setFixed(int row, int col, boolean fixed) {
        isFixed[row][col] = fixed;
    }
    
    /**
     * Obtiene el tablero completo
     * @return Matriz 9x9 con el tablero
     */
    public int[][] getBoard() {
        return board;
    }
    
    /**
     * Limpia el tablero (todos los valores a 0)
     */
    public void clear() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = EMPTY;
                isFixed[i][j] = false;
            }
        }
    }
    
    /**
     * Crea una copia profunda del tablero
     * @return Nueva instancia de SudokuBoard con los mismos valores
     */
    public SudokuBoard copy() {
        SudokuBoard copy = new SudokuBoard();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                copy.board[i][j] = this.board[i][j];
                copy.isFixed[i][j] = this.isFixed[i][j];
            }
        }
        return copy;
    }
    
    /**
     * Imprime el tablero en consola (útil para debugging)
     */
    public void print() {
        for (int i = 0; i < SIZE; i++) {
            if (i % SUBGRID_SIZE == 0 && i != 0) {
                System.out.println("------+-------+------");
            }
            for (int j = 0; j < SIZE; j++) {
                if (j % SUBGRID_SIZE == 0 && j != 0) {
                    System.out.print("| ");
                }
                System.out.print(board[i][j] == EMPTY ? ". " : board[i][j] + " ");
            }
            System.out.println();
        }
    }
}
