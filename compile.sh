#!/bin/bash

# Script de compilación del proyecto Sudoku con Grafos (MVC)
# Compila todos los componentes: modelo, vista, controlador, grafo, solver, generador

echo "╔════════════════════════════════════════════════════╗"
echo "║  Compilando Sudoku con Grafos - Arquitectura MVC  ║"
echo "╚════════════════════════════════════════════════════╝"
echo ""

# Definir rutas
JAVAFX_PATH="javafx-sdk-21.0.9/lib"
SRC_DIR="src"
BIN_DIR="bin"

# Verificar que existe JavaFX
if [ ! -d "$JAVAFX_PATH" ]; then
    echo "❌ Error: No se encuentra JavaFX en $JAVAFX_PATH"
    echo "   Descarga JavaFX SDK 21 desde: https://gluonhq.com/products/javafx/"
    exit 1
fi

# Crear directorio bin si no existe
mkdir -p "$BIN_DIR"

echo "📦 Limpiando compilación anterior..."
rm -rf "$BIN_DIR"/*

echo ""
echo "🔧 Compilando componentes del proyecto..."
echo ""

# Compilar en orden de dependencias
echo "  [1/7] Compilando modelo (SudokuBoard)..."
javac -d "$BIN_DIR" "$SRC_DIR"/model/SudokuBoard.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar SudokuBoard"
    exit 1
fi

echo "  [2/7] Compilando grafo (SudokuGraph)..."
javac -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/graph/SudokuGraph.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar SudokuGraph"
    exit 1
fi

echo "  [3/7] Compilando solver de grafos (GraphSudokuSolver)..."
javac -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/graph/GraphSudokuSolver.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar GraphSudokuSolver"
    exit 1
fi

echo "  [4/7] Compilando generador (SudokuGenerator, SudokuSolver)..."
javac -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/solver/SudokuSolver.java
javac -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/generator/SudokuGenerator.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar generador"
    exit 1
fi

echo "  [5/7] Compilando modelo MVC (SudokuGraphModel)..."
javac -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/model/SudokuGraphModel.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar SudokuGraphModel"
    exit 1
fi

echo "  [6/7] Compilando controlador MVC (SudokuGraphController)..."
javac --module-path "$JAVAFX_PATH" --add-modules javafx.controls \
      -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/controller/SudokuGraphController.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar SudokuGraphController"
    exit 1
fi

echo "  [7/7] Compilando vista MVC (SudokuGraphView)..."
javac --module-path "$JAVAFX_PATH" --add-modules javafx.controls \
      -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/view/SudokuGraphView.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar SudokuGraphView"
    exit 1
fi

echo ""
echo "🎯 Compilando Main..."
javac --module-path "$JAVAFX_PATH" --add-modules javafx.controls \
      -cp "$BIN_DIR" -d "$BIN_DIR" "$SRC_DIR"/Main.java

if [ $? -ne 0 ]; then
    echo "❌ Error al compilar Main"
    exit 1
fi

echo ""
echo "✅ Compilación exitosa!"
echo ""
echo "📊 Estructura compilada:"
echo "   - Modelo: SudokuBoard, SudokuGraphModel"
echo "   - Vista: SudokuGraphView (JavaFX)"
echo "   - Controlador: SudokuGraphController"
echo "   - Grafo: SudokuGraph, GraphSudokuSolver"
echo "   - Generador: SudokuGenerator"
echo ""
echo "🚀 Para ejecutar la aplicación:"
echo "   ./run.sh"
echo ""
