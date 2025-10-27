# Notes

## Terminology

In the context of the **2048 game**:
* **A cell** is the main element of the game. It can contain either `0` (the cell is empty) or a power of two (e.g., 2, 4, 8, 16, 32, 64, 128, ...).
* **A map** is the main game field where everything happens (cells move, merge, etc.). It's a two-dimensional array
`int[mapHeight][mapWidth]`. It contains nested arrays - the rows. `mapHeight` is the number of rows, `mapWidth` is the number of cells in a row.

> [!NOTE]
> Alternative notation for the map size: `[height]x[width]` (e.g. 4x4)

## Implementation of the game

In different parts of the code, the map and the cells are implemented differently.

`game/GameMap.java`:
* `int[][] mainMap` is the main map array, that is modified during the game.
* Methods `moveRight` and `moveLeft` work with rows.
* Methods `moveUp` and `moveDown` work with columns.

> [!NOTE]
> The cells in both the `mainMap` array are powers of two.<br>
> For example: `[2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048]`

`editor/GameEditorDialog.java`:
* `ArrayList<ArrayList<Integer>> rawMainMap` is the main map array that is being edited.

> [!NOTE]
> Instead of powers of two, `rawMainMap` can contain either `0` (an empty cell) or **exponents** (i.e `2^n` where n is **the exponent**)<br>
> For example: `[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]` (from **2** to **2048**)

## Example map (4x4)

| **Column 1** | **Column 2** | **Column 3** | **Column 4** |           |
|:------------:|:------------:|:------------:|:------------:|:---------:|
|     *2*      |              |     *8*      |     *2*      | **Row 1** |
|              |              |     *2*      |     *8*      | **Row 2** |
|              |              |     *16*     |     *8*      | **Row 3** |
|     *4*      |     *2*      |     *16*     |     *2*      | **Row 4** |
