# Información del Formato TXT para Sudoku
# ========================================

## Estructura
El formato TXT representa el tablero completo de Sudoku como una cuadrícula de 9×9.

## Formato
```
9 líneas de texto
Cada línea tiene 9 dígitos
0 representa celda vacía
1-9 representan valores fijos
```

## Ejemplo
```txt
530070000
600195000
098000060
800060003
400803001
700020006
060000280
000419005
000080079
```

## Visualización

Este archivo representa el tablero:
```
5 3 0 | 0 7 0 | 0 0 0
6 0 0 | 1 9 5 | 0 0 0
0 9 8 | 0 0 0 | 0 6 0
------+-------+------
8 0 0 | 0 6 0 | 0 0 3
4 0 0 | 8 0 3 | 0 0 1
7 0 0 | 0 2 0 | 0 0 6
------+-------+------
0 6 0 | 0 0 0 | 2 8 0
0 0 0 | 4 1 9 | 0 0 5
0 0 0 | 0 8 0 | 0 7 9
```

## Notas
- Debe tener exactamente 9 líneas
- Cada línea debe tener exactamente 9 dígitos
- Se pueden incluir líneas de comentario con # al inicio
- Los espacios entre dígitos son opcionales y se ignoran

## Comparación con CSV

**TXT:**
- Más visual
- Representa el tablero completo
- Incluye celdas vacías (0)

**CSV:**
- Más compacto
- Solo lista celdas con valores
- Usa coordenadas explícitas
