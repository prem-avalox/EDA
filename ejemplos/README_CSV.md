# Información del Formato CSV para Sudoku
# ========================================

## Estructura
El formato CSV representa las celdas del Sudoku con valores iniciales.
Cada línea representa una celda con valor.

## Formato
```
fila,columna,valor
```

Donde:
- `fila`: número de fila (0-8)
- `columna`: número de columna (0-8)
- `valor`: número del Sudoku (1-9)

## Ejemplo
```csv
0,0,5
0,1,3
0,4,7
1,0,6
1,3,1
```

Esto representa:
- Fila 0, Columna 0: valor 5
- Fila 0, Columna 1: valor 3
- Fila 0, Columna 4: valor 7
- Fila 1, Columna 0: valor 6
- Fila 1, Columna 3: valor 1

## Notas
- Las celdas vacías no se incluyen en el archivo
- Se pueden usar líneas de comentario con #
- Los valores están en rango [1-9]
- Las coordenadas están en rango [0-8]

## Visualización como tablero

Archivo CSV:
```
0,0,5
0,1,3
```

Se convierte en:
```
5 3 0 | 0 0 0 | 0 0 0
0 0 0 | 0 0 0 | 0 0 0
...
```

(donde 0 = celda vacía)
