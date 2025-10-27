package com.game2048.game;

import static com.game2048.game.GameUtils.slideAndMergeRow;
import static com.game2048.game.GameUtils.reverseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

public class GameMap implements Cloneable {
    //================================================================================
    // Fields
    //================================================================================

	/**
	 * Map width and map height
	 */
    private final int mapWidth, mapHeight;

    /**
     * True if there are no empty cells left on the map
     */
    private boolean noEmptyCells = false;
    /**
     * Lambda that takes one Integer argument (score to add)
     */
    private final Consumer<Integer> addScore;
	/**
	 * Main map.
	 * Should be initialized like int[height][width] (that's because all nested arrays in the map are the rows)
	 */
    private int[][] mainMap;

    private static final Random random = new Random();

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Main constructor
     * @param mapWidth Map width
     * @param mapHeight Map height
     * @param presetMap Either int[][] or null
     * @param addScore Add score lambda
     * @throws Exception (from validateMap() method)
     */
    public GameMap(int mapWidth, int mapHeight, int[][] presetMap, Consumer<Integer> addScore) throws Exception {
    	this.mapWidth = mapWidth;
    	this.mapHeight = mapHeight;
    	this.addScore = addScore;

        mainMap = Objects.requireNonNullElseGet(presetMap, () -> new int[mapHeight][mapWidth]);
    	validateMap();
    }

    /**
     * Validates main map
     */
    private void validateMap() throws Exception {
    	if (mainMap.length == mapHeight) {
        	for (int[] row : mainMap) {
        		if (row.length != mapWidth) {
            		throw new Exception(String.format("row.length (%s) != mapWidth (%s)", row.length, mapWidth));
        		}
        	}
    	} else {
    		throw new Exception(String.format("mainMap.length (%s) != mapHeight (%s)", mainMap.length, mapHeight));
    	}
    }

    /**
     * Adds new cell to the map
     * @param changeMap Change map or not
     */
    public void addNewCell(boolean changeMap) {
        ArrayList<int[]> cords = new ArrayList<>();
        for (int i = 0; i < mainMap.length; i++) {
            int[] row = mainMap[i];
            for (int j = 0; j < row.length; j++) {
                int num = row[j];
                if (num == 0) {
                    cords.add(new int[]{i, j});
                }
            }
        }
        if (cords.isEmpty()) {
            noEmptyCells = true;
        } else {
            noEmptyCells = false;
            if (changeMap) {
                int[] cord = cords.get(random.nextInt(cords.size()));
                if (cord.length == 2) {
                	mainMap[cord[0]][cord[1]] = (Math.random() < 0.9) ? 2 : 4;
                }
            }
        }
    }

    /**
     * Calculates all cells count, used cells count and the biggest cell
     * @return int[] { all cells ; used cells ; highest cell }
     */
    public int[] calculateAllCellsUsedCellsAndBiggestCell() {
    	int highestCell = 0;
    	int allCells = 0, usedCells = 0;
    	for (int[] row : mainMap) {
    		for (int cell : row) {
    			allCells++;
    			if (cell != 0) {
    				usedCells++;
    			}
    			if (cell > highestCell) {
    				highestCell = cell;
    			}
    		}
    	}
    	return new int[] {allCells, usedCells, highestCell};
    }

    /**
     * Checks if any move possible to continue
     * @return Is any moves possible
     */
    public boolean canMove() {
        // Check empty cells
        for (int i = 0; i < mapHeight; ++i) {
            for (int j = 0; j < mapWidth; ++j) {
                if (mainMap[i][j] == 0) {
                    return true;
                }
            }
        }
        // Check horizontal
        for (int i = 0; i < mapHeight; ++i) {
            for (int j = 0; j < mapWidth - 1; ++j) {
                if (mainMap[i][j] == mainMap[i][j + 1]) {
                    return true;
                }
            }
        }
        // Check vertical
        for (int j = 0; j < mapWidth; ++j) {
            for (int i = 0; i < mapHeight - 1; ++i) {
                if (mainMap[i][j] == mainMap[i + 1][j]) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Make move and get updated board
     * @param dir Move
     */
    void makeMove(MoveEvent dir) {
        if (dir == MoveEvent.Left) {
            for (int i = 0; i < mapHeight; ++i) mainMap[i] = slideAndMergeRow(mainMap[i], addScore);
        } else if (dir == MoveEvent.Right) {
            for (int i = 0; i < mapHeight; ++i) {
                int[] row = mainMap[i];
                // Reverse row
                int[] reversed = reverseArray(row);
                // Slide and merge row
                int[] merged = slideAndMergeRow(reversed, addScore);
                // Reverse row
                mainMap[i] = reverseArray(merged);
            }
        } else if (dir == MoveEvent.Up) {
            for (int j = 0; j < mapWidth; ++j) {
                int[] col = new int[mapHeight];
                for (int i = 0; i < mapHeight; i++) {
                    col[i] = mainMap[i][j];
                }
                col = slideAndMergeRow(col, addScore);
                for (int i = 0; i < mapHeight; ++i) mainMap[i][j] = col[i];
            }
        } else if (dir == MoveEvent.Down) {
            for (int j = 0; j < mapWidth; ++j) {
                int[] col = new int[mapHeight];
                for (int i = 0; i < mapHeight; i++) {
                    col[i] = mainMap[i][j];
                }
                // Reverse column
                int[] reversed = reverseArray(col);
                // Slide and merge column
                int[] merged = slideAndMergeRow(reversed, addScore);
                // Reverse column
                int[] resCol = reverseArray(merged);
                for (int i = 0; i < mapHeight; ++i) mainMap[i][j] = resCol[i];
            }
        }
    }


    // New code ends

    //================================================================================
    // Utils
    //================================================================================

    /**
     * Replaces current mainMap to mainMap from another GameMap instance
     * @param map Another GameMap instance
     */
    public void replaceMap(GameMap map) {
    	this.mainMap = map.mainMap;
    }

    //================================================================================
    // Getters and setters
    //================================================================================

    // Getter for mainMap
	public int[][] getMainMap() {
		return mainMap;
	}

	// Getter for mapWidth
	public int getMapWidth() {
		return mapWidth;
	}

	// Getter for mapHeight
	public int getMapHeight() {
		return mapHeight;
	}

	// Getter for noEmptyCells
	public boolean isNoEmptyCells() {
		return noEmptyCells;
	}

    //================================================================================
    // Other methods
    //================================================================================

    @Override
    public GameMap clone() {
        try {
            GameMap cloned = (GameMap) super.clone();
            if (this.mainMap != null) {
                cloned.mainMap = new int[mapHeight][];
                for (int i = 0; i < mapHeight; i++) {
                    cloned.mainMap[i] = this.mainMap[i].clone();
                }
            }
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Arrays.deepHashCode(mainMap);
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		GameMap other = (GameMap) obj;
		return Arrays.deepEquals(mainMap, other.mainMap);
	}
}
