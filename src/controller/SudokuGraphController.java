package controller;

import model.SudokuGraphModel;
import generator.SudokuGenerator;
import javafx.application.Platform;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

/**
 * CONTROLADOR MVC - Gestiona la interacción entre Vista y Modelo
 * 
 * Responsabilidades:
 * - Manejar acciones del usuario (botones, menú)
 * - Coordinar operaciones entre modelo y vista
 * - Validar entrada de datos
 * - Gestionar carga/guardado de archivos
 */
public class SudokuGraphController {
    
    private SudokuGraphModel model;
    private Stage primaryStage;
    
    // Parámetros de configuración
    private boolean usarForwardChecking = true;
    private boolean usarAC3 = true;
    private int velocidadAnimacion = 50; // ms
    
    public SudokuGraphController(SudokuGraphModel model, Stage primaryStage) {
        this.model = model;
        this.primaryStage = primaryStage;
    }
    
    // ============ OPERACIONES DEL USUARIO ============
    
    /**
     * Genera un nuevo puzzle con la dificultad seleccionada
     */
    public void generarNuevoPuzzle(SudokuGenerator.Difficulty dificultad) {
        new Thread(() -> {
            model.generarPuzzle(dificultad);
        }).start();
    }
    
    /**
     * Resuelve el Sudoku actual usando grafos
     */
    public void resolverPuzzle() {
        new Thread(() -> {
            try {
                // Agregar pequeños delays para visualización
                Thread.sleep(100);
                model.resolverConGrafos(usarForwardChecking, usarAC3);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    /**
     * Limpia el tablero actual
     */
    public void limpiarTablero() {
        model.limpiar();
    }
    
    // ============ CARGA/GUARDADO DE ARCHIVOS ============
    
    /**
     * Abre diálogo para cargar desde CSV
     */
    public void cargarDesdeCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Cargar Sudoku desde CSV");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        
        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            new Thread(() -> {
                model.cargarDesdeCSV(file.getAbsolutePath());
            }).start();
        }
    }
    
    /**
     * Abre diálogo para cargar desde TXT
     */
    public void cargarDesdeTXT() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Cargar Sudoku desde TXT");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        
        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            new Thread(() -> {
                model.cargarDesdeTXT(file.getAbsolutePath());
            }).start();
        }
    }
    
    /**
     * Abre diálogo para guardar a CSV
     */
    public void guardarACSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Sudoku a CSV");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName("sudoku.csv");
        
        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            model.guardarACSV(file.getAbsolutePath());
        }
    }
    
    /**
     * Abre diálogo para guardar a TXT
     */
    public void guardarATXT() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Sudoku a TXT");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("sudoku.txt");
        
        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            model.guardarATXT(file.getAbsolutePath());
        }
    }
    
    // ============ CONFIGURACIÓN DE ALGORITMOS ============
    
    public void setUsarForwardChecking(boolean usar) {
        this.usarForwardChecking = usar;
    }
    
    public void setUsarAC3(boolean usar) {
        this.usarAC3 = usar;
    }
    
    public void setVelocidadAnimacion(int ms) {
        this.velocidadAnimacion = ms;
    }
    
    public boolean isUsarForwardChecking() {
        return usarForwardChecking;
    }
    
    public boolean isUsarAC3() {
        return usarAC3;
    }
    
    public int getVelocidadAnimacion() {
        return velocidadAnimacion;
    }
    
    // ============ CONSULTAS ============
    
    public SudokuGraphModel getModel() {
        return model;
    }
    
    /**
     * Cierra la aplicación
     */
    public void salir() {
        Platform.exit();
    }
}
