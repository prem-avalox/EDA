#!/bin/bash

# Script de ejecución del proyecto Sudoku con Grafos (MVC)

echo "╔════════════════════════════════════════════════════╗"
echo "║     Sudoku con Grafos - Lanzando Aplicación       ║"
echo "╚════════════════════════════════════════════════════╝"
echo ""

# Definir rutas
JAVAFX_PATH="javafx-sdk-21.0.9/lib"
BIN_DIR="bin"

# Verificar que existe el directorio bin
if [ ! -d "$BIN_DIR" ]; then
    echo "❌ Error: No se encuentra el directorio $BIN_DIR"
    echo "   Primero debes compilar con: ./compile.sh"
    exit 1
fi

# Verificar que existe JavaFX
if [ ! -d "$JAVAFX_PATH" ]; then
    echo "❌ Error: No se encuentra JavaFX en $JAVAFX_PATH"
    exit 1
fi

# Ejecutar la aplicación
echo "🚀 Iniciando interfaz gráfica JavaFX..."
echo ""

java --module-path "$JAVAFX_PATH" \
     --add-modules javafx.controls \
     -cp "$BIN_DIR" \
     Main

# Capturar código de salida
EXIT_CODE=$?

if [ $EXIT_CODE -ne 0 ]; then
    echo ""
    echo "❌ La aplicación terminó con errores (código: $EXIT_CODE)"
    exit $EXIT_CODE
fi

echo ""
echo "✅ Aplicación cerrada correctamente"
