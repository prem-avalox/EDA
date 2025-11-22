package model;

import graph.SudokuGraph;
import graph.SimpleGraphSolver;
import generator.SudokuGenerator;
import java.io.*;
import java.util.*;

/**
 * MODELO MVC - Gestiona los datos y la lógica del Sudoku con Grafos
 * 
 * Responsabilidades:
 * - Mantener el estado del tablero y el grafo
 * - Generar puzzles automáticamente
 * - Cargar/guardar desde archivos CSV/TXT
 * - Ejecutar algoritmos de resolución
 * - Notificar cambios a los observadores (Vista)
 */
public class SudokuGraphModel {
    
    private SudokuBoard board;
    private SudokuGraph graph;
    private SimpleGraphSolver solver;
    private SudokuGenerator generator;
    
    // Estadísticas del último solve
    private int pasos;
    private long tiempoMs;
    private boolean resuelto;
    
    // Patrón Observer para notificar cambios a la vista
    private List<ModelListener> listeners;
    
    public interface ModelListener {
        void onBoardChanged();
        void onGraphChanged();
        void onSolveProgress(int row, int col, int value, boolean isProbing);
        void onSolveComplete(boolean success, int steps, long timeMs);
        void onError(String message);
    }
    
    public SudokuGraphModel() {
        this.board = new SudokuBoard();
        this.graph = null;
        this.generator = new SudokuGenerator();
        this.listeners = new ArrayList<>();
        this.pasos = 0;
        this.tiempoMs = 0;
        this.resuelto = false;
    }
    
    // ============ GESTIÓN DE OBSERVADORES ============
    
    public void addListener(ModelListener listener) {
        listeners.add(listener);
    }
    
    public void removeListener(ModelListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyBoardChanged() {
        for (ModelListener listener : listeners) {
            listener.onBoardChanged();
        }
    }
    
    private void notifyGraphChanged() {
        for (ModelListener listener : listeners) {
            listener.onGraphChanged();
        }
    }
    
    private void notifySolveProgress(int row, int col, int value, boolean isProbing) {
        for (ModelListener listener : listeners) {
            listener.onSolveProgress(row, col, value, isProbing);
        }
    }
    
    private void notifySolveComplete(boolean success, int steps, long timeMs) {
        for (ModelListener listener : listeners) {
            listener.onSolveComplete(success, steps, timeMs);
        }
    }
    
    private void notifyError(String message) {
        for (ModelListener listener : listeners) {
            listener.onError(message);
        }
    }
    
    // ============ GENERACIÓN AUTOMÁTICA ============
    
    public void generarPuzzle(SudokuGenerator.Difficulty dificultad) {
        try {
            board = generator.generate(dificultad);
            construirGrafo();
            pasos = 0;
            tiempoMs = 0;
            resuelto = false;
            notifyBoardChanged();
            notifyGraphChanged();
        } catch (Exception e) {
            notifyError("Error al generar puzzle: " + e.getMessage());
        }
    }
    
    // ============ CARGA DESDE ARCHIVO ============
    
    /**
     * Carga un tablero desde archivo CSV
     * Formato: fila,columna,valor (para celdas con valores)
     * Ejemplo:
     * 0,0,5
     * 0,1,3
     * 1,0,6
     */
    public void cargarDesdeCSV(String rutaArchivo) {
        try {
            board = new SudokuBoard();
            try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
                String linea;
                
                while ((linea = br.readLine()) != null) {
                    linea = linea.trim();
                    if (linea.isEmpty() || linea.startsWith("#")) continue;
                    
                    String[] partes = linea.split(",");
                    if (partes.length != 3) {
                        throw new IllegalArgumentException("Formato inválido: " + linea);
                    }
                    
                    int row = Integer.parseInt(partes[0].trim());
                    int col = Integer.parseInt(partes[1].trim());
                    int valor = Integer.parseInt(partes[2].trim());
                    
                    if (row < 0 || row >= 9 || col < 0 || col >= 9 || valor < 1 || valor > 9) {
                        throw new IllegalArgumentException("Valores fuera de rango: " + linea);
                    }
                    
                    board.setCell(row, col, valor);
                }
            }
            
            construirGrafo();
            pasos = 0;
            tiempoMs = 0;
            resuelto = false;
            notifyBoardChanged();
            notifyGraphChanged();
            
        } catch (IOException e) {
            notifyError("Error al leer archivo: " + e.getMessage());
        } catch (Exception e) {
            notifyError("Error al cargar CSV: " + e.getMessage());
        }
    }
    
    /**
     * Carga un tablero desde archivo TXT
     * Formato: 9 líneas con 9 números cada una (0 para vacío)
     * Ejemplo:
     * 530070000
     * 600195000
     * 098000060
     */
    public void cargarDesdeTXT(String rutaArchivo) {
        try {
            board = new SudokuBoard();
            try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
                
                for (int row = 0; row < 9; row++) {
                    String linea = br.readLine();
                    if (linea == null) {
                        throw new IllegalArgumentException("Archivo incompleto, faltan filas");
                    }
                    
                    linea = linea.trim().replace(" ", "");
                    if (linea.length() != 9) {
                        throw new IllegalArgumentException("Fila " + row + " debe tener 9 dígitos");
                    }
                    
                    for (int col = 0; col < 9; col++) {
                        char c = linea.charAt(col);
                        if (!Character.isDigit(c)) {
                            throw new IllegalArgumentException("Carácter inválido en fila " + row + ", columna " + col);
                        }
                        
                        int valor = Character.getNumericValue(c);
                        if (valor < 0 || valor > 9) {
                            throw new IllegalArgumentException("Valor fuera de rango: " + valor);
                        }
                        
                        if (valor != 0) {
                            board.setCell(row, col, valor);
                        }
                    }
                }
            }
            
            construirGrafo();
            pasos = 0;
            tiempoMs = 0;
            resuelto = false;
            notifyBoardChanged();
            notifyGraphChanged();
            
        } catch (IOException e) {
            notifyError("Error al leer archivo: " + e.getMessage());
        } catch (Exception e) {
            notifyError("Error al cargar TXT: " + e.getMessage());
        }
    }
    
    // ============ GUARDAR A ARCHIVO ============
    
    public void guardarACSV(String rutaArchivo) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(rutaArchivo));
            pw.println("# Sudoku - Formato CSV");
            pw.println("# fila,columna,valor");
            
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    int valor = board.getCell(row, col);
                    if (valor != SudokuBoard.EMPTY) {
                        pw.println(row + "," + col + "," + valor);
                    }
                }
            }
            pw.close();
        } catch (IOException e) {
            notifyError("Error al guardar CSV: " + e.getMessage());
        }
    }
    
    public void guardarATXT(String rutaArchivo) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(rutaArchivo));
            pw.println("# Sudoku - Formato TXT");
            
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    int valor = board.getCell(row, col);
                    pw.print(valor == SudokuBoard.EMPTY ? "0" : valor);
                }
                pw.println();
            }
            pw.close();
        } catch (IOException e) {
            notifyError("Error al guardar TXT: " + e.getMessage());
        }
    }
    
    // ============ CONSTRUCCIÓN DEL GRAFO ============
    
    private void construirGrafo() {
        graph = new SudokuGraph();
        graph.cargarTablero(board);
    }
    
    // ============ RESOLUCIÓN CON GRAFOS ============
    
    public void resolverConGrafos(boolean ignorado1, boolean ignorado2) {
        if (graph == null) {
            construirGrafo();
        }
        
        solver = new SimpleGraphSolver(graph);
        
        // Configurar listener para visualización
        solver.setListener(new SimpleGraphSolver.SolverListener() {
            @Override
            public void onProbe(int row, int col, int value) {
                notifySolveProgress(row, col, value, true);
                try {
                    Thread.sleep(50); // Delay para visualización
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            @Override
            public void onBacktrack(int row, int col) {
                notifySolveProgress(row, col, 0, false);
                try {
                    Thread.sleep(50); // Delay para visualización
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            @Override
            public void onSolution(int row, int col, int value) {
                notifySolveProgress(row, col, value, true);
            }
        });
        
        // Resolver
        long inicio = System.currentTimeMillis();
        resuelto = solver.resolver();
        long fin = System.currentTimeMillis();
        
        tiempoMs = fin - inicio;
        pasos = solver.getPasos();
        
        // Actualizar board con la solución
        if (resuelto) {
            graph.guardarEnTablero(board);
        }
        
        notifyBoardChanged();
        notifySolveComplete(resuelto, pasos, tiempoMs);
    }
    
    // ============ GETTERS ============
    
    public SudokuBoard getBoard() {
        return board;
    }
    
    public SudokuGraph getGraph() {
        return graph;
    }
    
    public int getPasos() {
        return pasos;
    }
    
    public long getTiempoMs() {
        return tiempoMs;
    }
    
    public boolean isResuelto() {
        return resuelto;
    }
    
    public Map<String, Object> getEstadisticas() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pasos", pasos);
        stats.put("tiempo_ms", tiempoMs);
        stats.put("resuelto", resuelto);
        
        if (graph != null) {
            stats.put("nodos", 81);
            stats.put("aristas", graph.getNumeroAristas());
        }
        
        return stats;
    }
    
    public void limpiar() {
        board = new SudokuBoard();
        graph = null;
        solver = null;
        pasos = 0;
        tiempoMs = 0;
        resuelto = false;
        notifyBoardChanged();
    }
}
