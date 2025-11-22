package view;

import controller.SudokuGraphController;
import model.SudokuGraphModel;
import model.SudokuBoard;
import generator.SudokuGenerator;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.*;

/**
 * VISTA MVC - Interfaz Gráfica del Sudoku con Grafos
 * 
 * Visualiza:
 * - Tablero de Sudoku con colores
 * - Información del grafo (nodos, aristas)
 * - Proceso de resolución paso a paso
 * - Estadísticas en tiempo real
 * - Menú de opciones y algoritmos
 */
public class SudokuGraphView extends Application implements SudokuGraphModel.ModelListener {
    
    // Componentes MVC
    private SudokuGraphModel model;
    private SudokuGraphController controller;
    
    // Componentes de UI - Tablero
    private GridPane gridPane;
    private Label[][] cellLabels;
    private Pane[][] cellBackgrounds;
    
    // Componentes de UI - Info
    private Label statusLabel;
    private Label pasosLabel;
    private Label tiempoLabel;
    private Label nodosLabel;
    private Label aristasLabel;
    private TextArea logArea;
    
    // Componentes de UI - Controles
    private Button solveButton;
    private Button newGameButton;
    private Button clearButton;
    private ComboBox<SudokuGenerator.Difficulty> difficultyComboBox;
    private Slider velocidadSlider;
    
    // Panel de visualización del grafo (reservado para futuras extensiones)
    // private Pane graphPane;
    // private Map<String, Circle> nodeCircles;
    // private List<Line> edgeLines;
    
    // Constantes de visualización
    private static final int CELL_SIZE = 50;
    private static final Color COLOR_FIXED = Color.BLACK;
    private static final Color COLOR_SOLVING = Color.BLUE;
    private static final Color COLOR_BACKTRACK = Color.RED;
    private static final Color COLOR_SUCCESS = Color.GREEN;
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Sudoku con Grafos - Proyecto EDAII");
        
        // Inicializar modelo y controlador
        model = new SudokuGraphModel();
        controller = new SudokuGraphController(model, primaryStage);
        model.addListener(this);
        
        cellLabels = new Label[9][9];
        cellBackgrounds = new Pane[9][9];
        // nodeCircles = new HashMap<>();
        // edgeLines = new ArrayList<>();
        
        // Crear interfaz
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #eceff1;");
        
        // Panel superior: Menú
        MenuBar menuBar = createMenuBar();
        
        // Panel izquierdo: Tablero + Info del Grafo
        VBox leftPanel = createLeftPanel();
        
        // Panel central: Controles y Algoritmos
        VBox centerPanel = createCenterPanel();
        
        // Panel derecho: Visualización y Log
        VBox rightPanel = createRightPanel();
        
        // Ensamblar
        VBox topContainer = new VBox(menuBar);
        root.setTop(topContainer);
        root.setLeft(leftPanel);
        root.setCenter(centerPanel);
        root.setRight(rightPanel);
        
        // Generar puzzle inicial
        controller.generarNuevoPuzzle(SudokuGenerator.Difficulty.MEDIO);
        
        // Configurar escena
        Scene scene = new Scene(root, 1400, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    // ============ CONSTRUCCIÓN DE LA INTERFAZ ============
    
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        
        // Menú Archivo
        Menu menuArchivo = new Menu("Archivo");
        MenuItem itemCargarCSV = new MenuItem("Cargar desde CSV...");
        itemCargarCSV.setOnAction(e -> controller.cargarDesdeCSV());
        
        MenuItem itemCargarTXT = new MenuItem("Cargar desde TXT...");
        itemCargarTXT.setOnAction(e -> controller.cargarDesdeTXT());
        
        MenuItem itemGuardarCSV = new MenuItem("Guardar a CSV...");
        itemGuardarCSV.setOnAction(e -> controller.guardarACSV());
        
        MenuItem itemGuardarTXT = new MenuItem("Guardar a TXT...");
        itemGuardarTXT.setOnAction(e -> controller.guardarATXT());
        
        MenuItem itemSalir = new MenuItem("Salir");
        itemSalir.setOnAction(e -> controller.salir());
        
        menuArchivo.getItems().addAll(
            itemCargarCSV, itemCargarTXT,
            new SeparatorMenuItem(),
            itemGuardarCSV, itemGuardarTXT,
            new SeparatorMenuItem(),
            itemSalir
        );
        
        // Menú Generar
        Menu menuGenerar = new Menu("Generar");
        MenuItem itemFacil = new MenuItem("Puzzle Fácil");
        itemFacil.setOnAction(e -> controller.generarNuevoPuzzle(SudokuGenerator.Difficulty.FACIL));
        
        MenuItem itemMedio = new MenuItem("Puzzle Medio");
        itemMedio.setOnAction(e -> controller.generarNuevoPuzzle(SudokuGenerator.Difficulty.MEDIO));
        
        MenuItem itemDificil = new MenuItem("Puzzle Difícil");
        itemDificil.setOnAction(e -> controller.generarNuevoPuzzle(SudokuGenerator.Difficulty.DIFICIL));
        
        menuGenerar.getItems().addAll(itemFacil, itemMedio, itemDificil);
        
        // Menú Exportar
        Menu menuExportar = new Menu("Exportar");
        MenuItem itemExportarCSV = new MenuItem("Exportar puzzle actual a CSV...");
        itemExportarCSV.setOnAction(e -> controller.guardarACSV());
        
        MenuItem itemExportarTXT = new MenuItem("Exportar puzzle actual a TXT...");
        itemExportarTXT.setOnAction(e -> controller.guardarATXT());
        
        MenuItem itemCrearEjemplo = new MenuItem("📝 Crear ejemplo CSV vacío");
        itemCrearEjemplo.setOnAction(e -> crearEjemploCSV());
        
        menuExportar.getItems().addAll(itemExportarCSV, itemExportarTXT, new SeparatorMenuItem(), itemCrearEjemplo);
        
        // Menú Ayuda
        Menu menuAyuda = new Menu("Ayuda");
        MenuItem itemAcerca = new MenuItem("Acerca de...");
        itemAcerca.setOnAction(e -> mostrarAcercaDe());
        
        MenuItem itemFormatos = new MenuItem("Formatos CSV/TXT");
        itemFormatos.setOnAction(e -> mostrarAyudaFormatos());
        
        menuAyuda.getItems().addAll(itemAcerca, itemFormatos);
        
        menuBar.getMenus().addAll(menuArchivo, menuGenerar, menuExportar, menuAyuda);
        return menuBar;
    }
    
    private VBox createLeftPanel() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setStyle("-fx-background-color: white; -fx-border-color: #cfd8dc; -fx-border-width: 2;");
        panel.setPrefWidth(500);
        
        // Título
        Label titleLabel = new Label("TABLERO SUDOKU");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.DARKBLUE);
        
        // Tablero
        gridPane = createSudokuGrid();
        
        // Información del grafo
        VBox infoBox = createGraphInfoBox();
        
        panel.getChildren().addAll(titleLabel, gridPane, infoBox);
        return panel;
    }
    
    private GridPane createSudokuGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setStyle("-fx-background-color: black; -fx-border-color: black; -fx-border-width: 3;");
        
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                StackPane cellContainer = new StackPane();
                
                // Fondo de celda
                Pane background = new Pane();
                background.setPrefSize(CELL_SIZE, CELL_SIZE);
                background.setStyle(getCellStyle(row, col, false));
                cellBackgrounds[row][col] = background;
                
                // Label con número
                Label label = new Label("");
                label.setFont(Font.font("Arial", FontWeight.BOLD, 20));
                label.setAlignment(Pos.CENTER);
                cellLabels[row][col] = label;
                
                cellContainer.getChildren().addAll(background, label);
                grid.add(cellContainer, col, row);
            }
        }
        
        return grid;
    }
    
    private String getCellStyle(int row, int col, boolean isFixed) {
        StringBuilder style = new StringBuilder();
        style.append("-fx-background-color: ");
        style.append(isFixed ? "#e0e0e0" : "white");
        style.append("; -fx-border-color: ");
        
        String top = (row % 3 == 0) ? "black" : "gray";
        String right = ((col + 1) % 3 == 0) ? "black" : "gray";
        String bottom = ((row + 1) % 3 == 0) ? "black" : "gray";
        String left = (col % 3 == 0) ? "black" : "gray";
        
        style.append(top).append(" ").append(right).append(" ")
             .append(bottom).append(" ").append(left);
        style.append("; -fx-border-width: ");
        
        String topWidth = (row % 3 == 0) ? "2" : "1";
        String rightWidth = ((col + 1) % 3 == 0) ? "2" : "1";
        String bottomWidth = ((row + 1) % 3 == 0) ? "2" : "1";
        String leftWidth = (col % 3 == 0) ? "2" : "1";
        
        style.append(topWidth).append(" ").append(rightWidth).append(" ")
             .append(bottomWidth).append(" ").append(leftWidth).append(";");
        
        return style.toString();
    }
    
    private VBox createGraphInfoBox() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #bdbdbd; -fx-border-width: 1; -fx-border-radius: 5;");
        
        Label titleLabel = new Label("📊 INFORMACIÓN DEL GRAFO");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        nodosLabel = new Label("Nodos: 81 (9×9 celdas)");
        nodosLabel.setFont(Font.font("Arial", 12));
        
        aristasLabel = new Label("Aristas: ~810 conexiones");
        aristasLabel.setFont(Font.font("Arial", 12));
        
        Label infoLabel = new Label("Cada nodo conecta con ~20 vecinos");
        infoLabel.setFont(Font.font("Arial", 11));
        infoLabel.setTextFill(Color.GRAY);
        
        box.getChildren().addAll(titleLabel, nodosLabel, aristasLabel, infoLabel);
        return box;
    }
    
    private VBox createCenterPanel() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPrefWidth(400);
        
        // Estado
        statusLabel = new Label("Listo para resolver");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        statusLabel.setTextFill(Color.GREEN);
        
        // Estadísticas
        VBox statsBox = createStatsBox();
        
        // Controles principales
        VBox controlBox = createControlBox();
        
        // Configuración de algoritmos
        VBox algorithmBox = createAlgorithmBox();
        
        // Leyenda de colores
        HBox legendBox = createLegend();
        
        panel.getChildren().addAll(statusLabel, statsBox, controlBox, algorithmBox, legendBox);
        return panel;
    }
    
    private VBox createStatsBox() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: white; -fx-border-color: #90caf9; -fx-border-width: 2; -fx-border-radius: 5;");
        
        Label titleLabel = new Label("⏱️ ESTADÍSTICAS");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        pasosLabel = new Label("Pasos: 0");
        pasosLabel.setFont(Font.font("Arial", 12));
        
        tiempoLabel = new Label("Tiempo: 0 ms");
        tiempoLabel.setFont(Font.font("Arial", 12));
        
        box.getChildren().addAll(titleLabel, pasosLabel, tiempoLabel);
        return box;
    }
    
    private VBox createControlBox() {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        
        // Selector de dificultad
        HBox diffBox = new HBox(10);
        diffBox.setAlignment(Pos.CENTER);
        Label diffLabel = new Label("Dificultad:");
        diffLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        
        difficultyComboBox = new ComboBox<>();
        difficultyComboBox.getItems().addAll(
            SudokuGenerator.Difficulty.FACIL,
            SudokuGenerator.Difficulty.MEDIO,
            SudokuGenerator.Difficulty.DIFICIL
        );
        difficultyComboBox.setValue(SudokuGenerator.Difficulty.MEDIO);
        difficultyComboBox.setPrefWidth(120);
        
        diffBox.getChildren().addAll(diffLabel, difficultyComboBox);
        
        // Botones
        newGameButton = new Button("🎲 Nuevo Puzzle");
        newGameButton.setPrefWidth(180);
        newGameButton.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        newGameButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        newGameButton.setOnAction(e -> {
            controller.generarNuevoPuzzle(difficultyComboBox.getValue());
        });
        
        solveButton = new Button("🧩 Resolver con Grafos");
        solveButton.setPrefWidth(180);
        solveButton.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        solveButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        solveButton.setOnAction(e -> {
            controller.resolverPuzzle();
        });
        
        clearButton = new Button("🗑️ Limpiar");
        clearButton.setPrefWidth(180);
        clearButton.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        clearButton.setStyle("-fx-background-color: #FF5722; -fx-text-fill: white;");
        clearButton.setOnAction(e -> {
            controller.limpiarTablero();
        });
        
        box.getChildren().addAll(diffBox, newGameButton, solveButton, clearButton);
        return box;
    }
    
    private VBox createAlgorithmBox() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #e1f5fe; -fx-border-color: #0277bd; -fx-border-width: 2; -fx-border-radius: 5;");
        
        Label titleLabel = new Label("🎨 COLORACIÓN DE GRAFOS");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        Label infoLabel = new Label("Algoritmo: Búsqueda con grafos simple");
        infoLabel.setFont(Font.font("Arial", 11));
        infoLabel.setWrapText(true);
        
        Label conceptosLabel = new Label(
            "✓ Nodos y aristas\n" +
            "✓ Validación por vecindad\n" +
            "✓ Heurística de grado"
        );
        conceptosLabel.setFont(Font.font("Arial", 10));
        conceptosLabel.setStyle("-fx-text-fill: #424242;");
        
        Label velocidadLabel = new Label("Velocidad de animación:");
        velocidadLabel.setFont(Font.font("Arial", 11));
        
        velocidadSlider = new Slider(10, 200, 50);
        velocidadSlider.setShowTickLabels(true);
        velocidadSlider.setShowTickMarks(true);
        velocidadSlider.setMajorTickUnit(50);
        velocidadSlider.setBlockIncrement(10);
        velocidadSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            controller.setVelocidadAnimacion(newVal.intValue());
        });
        
        box.getChildren().addAll(titleLabel, infoLabel, conceptosLabel,
                                  velocidadLabel, velocidadSlider);
        return box;
    }
    
    private HBox createLegend() {
        HBox legend = new HBox(15);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(15, 0, 0, 0));
        
        legend.getChildren().addAll(
            createLegendItem("⬛ Original", COLOR_FIXED),
            createLegendItem("🔵 Probando", COLOR_SOLVING),
            createLegendItem("🔴 Backtrack", COLOR_BACKTRACK),
            createLegendItem("🟢 Resuelto", COLOR_SUCCESS)
        );
        
        return legend;
    }
    
    private HBox createLegendItem(String text, Color color) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER);
        
        Label label = new Label(text);
        label.setFont(Font.font("Arial", 10));
        
        item.getChildren().add(label);
        return item;
    }
    
    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(400);
        
        Label titleLabel = new Label("📝 LOG DE EVENTOS");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(30);
        logArea.setWrapText(true);
        logArea.setStyle("-fx-control-inner-background: #263238; -fx-text-fill: #00ff00; -fx-font-family: 'Courier New'; -fx-font-size: 11;");
        
        panel.getChildren().addAll(titleLabel, logArea);
        return panel;
    }
    
    // ============ IMPLEMENTACIÓN DE ModelListener ============
    
    @Override
    public void onBoardChanged() {
        Platform.runLater(() -> {
            updateBoardDisplay();
            addLog("Tablero actualizado");
        });
    }
    
    @Override
    public void onGraphChanged() {
        Platform.runLater(() -> {
            updateGraphInfo();
            addLog("Grafo reconstruido: 81 nodos, ~810 aristas");
        });
    }
    
    @Override
    public void onSolveProgress(int row, int col, int value, boolean isProbing) {
        Platform.runLater(() -> {
            Label cell = cellLabels[row][col];
            Pane background = cellBackgrounds[row][col];
            
            if (value == 0) {
                // Backtrack
                cell.setText("");
                cell.setTextFill(COLOR_BACKTRACK);
                background.setStyle(getCellStyle(row, col, false) + " -fx-background-color: #ffcdd2;");
            } else if (isProbing) {
                // Probando valor
                cell.setText(String.valueOf(value));
                cell.setTextFill(COLOR_SOLVING);
                background.setStyle(getCellStyle(row, col, false) + " -fx-background-color: #bbdefb;");
            }
            
            // Delay para visualización
            try {
                Thread.sleep(controller.getVelocidadAnimacion());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }
    
    @Override
    public void onSolveComplete(boolean success, int steps, long timeMs) {
        Platform.runLater(() -> {
            if (success) {
                statusLabel.setText("✅ ¡RESUELTO!");
                statusLabel.setTextFill(COLOR_SUCCESS);
                highlightSolution();
                addLog("=============================");
                addLog("✅ SUDOKU RESUELTO CON ÉXITO");
                addLog("=============================");
            } else {
                statusLabel.setText("❌ Sin solución");
                statusLabel.setTextFill(COLOR_BACKTRACK);
                addLog("❌ No se encontró solución");
            }
            
            pasosLabel.setText("Pasos: " + steps);
            tiempoLabel.setText("Tiempo: " + timeMs + " ms");
            
            addLog("Pasos totales: " + steps);
            addLog("Tiempo de ejecución: " + timeMs + " ms");
            addLog("Algoritmos usados:");
            if (controller.isUsarForwardChecking()) addLog("  - Forward Checking");
            if (controller.isUsarAC3()) addLog("  - Arc Consistency (AC-3)");
            
            solveButton.setDisable(false);
            newGameButton.setDisable(false);
        });
    }
    
    @Override
    public void onError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Ha ocurrido un error");
            alert.setContentText(message);
            alert.showAndWait();
            
            addLog("❌ ERROR: " + message);
        });
    }
    
    // ============ MÉTODOS AUXILIARES DE VISUALIZACIÓN ============
    
    private void updateBoardDisplay() {
        SudokuBoard board = model.getBoard();
        
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = board.getCell(row, col);
                Label cell = cellLabels[row][col];
                Pane background = cellBackgrounds[row][col];
                
                if (value == SudokuBoard.EMPTY) {
                    cell.setText("");
                } else {
                    cell.setText(String.valueOf(value));
                }
                
                if (board.isFixed(row, col)) {
                    cell.setTextFill(COLOR_FIXED);
                    background.setStyle(getCellStyle(row, col, true));
                } else {
                    cell.setTextFill(COLOR_SOLVING);
                    background.setStyle(getCellStyle(row, col, false));
                }
            }
        }
    }
    
    private void updateGraphInfo() {
        Map<String, Object> stats = model.getEstadisticas();
        
        if (stats.containsKey("nodos")) {
            nodosLabel.setText("Nodos: " + stats.get("nodos"));
        }
        
        if (stats.containsKey("aristas")) {
            aristasLabel.setText("Aristas: " + stats.get("aristas"));
        }
    }
    
    private void highlightSolution() {
        SudokuBoard board = model.getBoard();
        
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (!board.isFixed(row, col)) {
                    cellLabels[row][col].setTextFill(COLOR_SUCCESS);
                    cellBackgrounds[row][col].setStyle(
                        getCellStyle(row, col, false) + " -fx-background-color: #c8e6c9;"
                    );
                }
            }
        }
    }
    
    private void addLog(String message) {
        String timestamp = java.time.LocalTime.now().toString().substring(0, 8);
        logArea.appendText("[" + timestamp + "] " + message + "\n");
    }
    
    private void crearEjemploCSV() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Crear CSV vacío");
        alert.setHeaderText("Formato CSV para Sudoku");
        alert.setContentText(
            "Formato: fila,columna,valor\n" +
            "Ejemplo:\n\n" +
            "0,0,5\n" +
            "0,1,3\n" +
            "0,4,7\n" +
            "1,0,6\n" +
            "1,3,1\n\n" +
            "Filas y columnas van de 0 a 8\n" +
            "Valores van de 1 a 9\n\n" +
            "También puedes:\n" +
            "1. Generar un puzzle desde el menú\n" +
            "2. Menú Exportar → Guardar a CSV\n" +
            "3. Editar el archivo generado"
        );
        alert.showAndWait();
    }
    
    private void mostrarAyudaFormatos() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ayuda - Formatos");
        alert.setHeaderText("Formatos soportados: CSV y TXT");
        alert.setContentText(
            "═══ FORMATO CSV ═══\n" +
            "fila,columna,valor\n" +
            "0,0,5\n" +
            "0,1,3\n" +
            "Solo incluye celdas con valores.\n\n" +
            "═══ FORMATO TXT ═══\n" +
            "9 líneas de 9 dígitos\n" +
            "530070000\n" +
            "600195000\n" +
            "098000060\n" +
            "...\n" +
            "0 = celda vacía\n\n" +
            "═══ SIN ARCHIVO? ═══\n" +
            "1. Usa el menú Generar\n" +
            "2. Luego Exportar → CSV/TXT\n" +
            "3. Edita el archivo creado"
        );
        alert.showAndWait();
    }
    
    private void mostrarAcercaDe() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Acerca de");
        alert.setHeaderText("Sudoku con Coloración de Grafos");
        alert.setContentText(
            "═══════════════════════════════════\n" +
            "Proyecto: Estructura de Datos 2\n" +
            "═══════════════════════════════════\n\n" +
            
            "📊 Estructura del Grafo:\n" +
            "• NODOS: 81 (cada celda del Sudoku)\n" +
            "• ARISTAS: ~810 (conexiones entre celdas)\n" +
            "• GRADO: Cada nodo tiene ~20 vecinos\n" +
            "  - 8 en la misma fila\n" +
            "  - 8 en la misma columna\n" +
            "  - 4 en el mismo subcuadro 3×3\n\n" +
            
            "🎨 Coloración de Grafos:\n" +
            "• Los números 1-9 son \"colores\"\n" +
            "• Dos nodos conectados (vecinos) NO pueden\n" +
            "  tener el mismo color\n" +
            "• Resolver el Sudoku = Colorear correctamente\n" +
            "  todos los nodos del grafo\n\n" +
            
            "🔍 Algoritmo de Búsqueda:\n" +
            "1. Buscar nodo vacío con menos opciones\n" +
            "2. Probar valores del 1 al 9\n" +
            "3. Verificar vecinos (usando aristas)\n" +
            "4. Si ningún vecino tiene ese valor, asignar\n" +
            "5. Si no funciona, probar otro valor\n" +
            "6. Continuar hasta resolver todo el grafo\n\n" +
            
            "💡 Conceptos de Grafos:\n" +
            "• Representación con nodos y aristas\n" +
            "• Validación por vecindad\n" +
            "• Heurística de grado de restricción\n" +
            "• Búsqueda recursiva simple\n\n" +
            
            "© 2024 EDAII - Estructura de Datos 2"
        );
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
