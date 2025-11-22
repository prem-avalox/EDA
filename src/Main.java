import view.SudokuGraphView;

/**
 * MAIN - Punto de entrada del proyecto Sudoku con Grafos
 * 
 * Este proyecto resuelve Sudoku usando Coloración de Grafos:
 * - 81 nodos (celdas del Sudoku 9×9)
 * - ~810 aristas (restricciones entre celdas)
 * - Números 1-9 como "colores"
 * - Dos nodos conectados no pueden tener el mismo color
 * 
 * ESTRUCTURA:
 * - model/: Lógica de negocio (SudokuGraphModel)
 * - view/: Interfaz JavaFX (SudokuGraphView)
 * - controller/: Coordinación MVC (SudokuGraphController)
 * - graph/: Implementación del grafo (SudokuGraph, SimpleGraphSolver)
 * - generator/: Generación de puzzles
 * 
 * CONCEPTOS DE GRAFOS:
 * - Nodos y aristas
 * - Grado de nodos (~20 vecinos)
 * - Validación por vecindad
 * - Búsqueda recursiva
 * 
 * @author Proyecto EDAII
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║     SUDOKU CON GRAFOS - Proyecto EDAII            ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("🎯 Concepto: Sudoku como Coloración de Grafos");
        System.out.println();
        System.out.println("📊 Estructura del Grafo:");
        System.out.println("   - 81 nodos (celdas 9×9)");
        System.out.println("   - ~810 aristas (restricciones)");
        System.out.println("   - Cada nodo conectado con ~20 vecinos");
        System.out.println();
        System.out.println("🎨 Coloración:");
        System.out.println("   - Números 1-9 son \"colores\"");
        System.out.println("   - Nodos conectados → colores diferentes");
        System.out.println();
        System.out.println("⚙️  Arquitectura: MVC (Model-View-Controller)");
        System.out.println();
        System.out.println("📁 Entrada de datos:");
        System.out.println("   - Generación automática (3 dificultades)");
        System.out.println("   - Desde archivo CSV (fila,columna,valor)");
        System.out.println("   - Desde archivo TXT (matriz 9×9)");
        System.out.println();
        System.out.println("🚀 Iniciando interfaz gráfica...");
        System.out.println("════════════════════════════════════════════════════");
        System.out.println();
        
        // Lanzar aplicación JavaFX
        SudokuGraphView.main(args);
    }
}
