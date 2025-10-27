package com.game2048.game;

import com.game2048.GameManager;
import com.game2048.themeManager.ThemeManager;

import javax.swing.*;

import java.awt.*;
import java.util.*;

public class Game {
    //================================================================================
    // Main fields
    //================================================================================

	/**
	 * Map width and map height
	 */
    private final int mapWidth, mapHeight;
    /**
     * Main game map
     */
    private final GameMap mainGameMap;
    /**
     * Main panel
     */
    private JPanel mainPanel;
    /**
     * Current score
     */
    private int score;
    /**
     * Is game running? Yes (true) or no (false)
     */
    private boolean isGameRunning = true;
    /**
     * Is game over? Yes (true) or no (false)
     */
    private boolean isGameOver = false;
    /**
     * Cells array (in UI)
     */
    private final ArrayList<JLabel> cells = new ArrayList<>();
    /**
     * Main theme manager
     */
    private final ThemeManager themeManager;
    /**
     * Main game manager
     */
    private final GameManager gameManager;
    /**
     * Autoplay manager
     */
    private final AutoplayManager autoplayManager;

    //================================================================================
    // Undo
    //================================================================================
    private boolean canUndo = true;
    private GameMap undoMap;
    private int undoScore = 0;

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Prepares cells
     */
    private void prepareMapUI() {
        for (int i = 0; i < mapWidth * mapHeight; i++) {
            JLabel label = new JLabel("", SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 36));
            label.setOpaque(true);
            label.setBackground(Color.white);
            cells.add(label);
            mainPanel.add(label);
        }
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    /**
     * Used for cells transition animation (see renderMap method)
     */
    private static Integer tempAnimatedCellsCount = 0;

    /**
     * Renders map
     */
    public void renderMap() {
        HashMap<Integer, String> theme = themeManager.getCurrentTheme();

        // For animated transition
        final int allCellsCount = mapWidth * mapHeight;
        boolean isAnimsEnabled = gameManager.isAnimationsEnabled();

        if (isAnimsEnabled) {
        	isGameRunning = false;
        }

        int[][] map = mainGameMap.getMainMap();

        for (int i = 0; i < map.length; i++) {
            int[] row = map[i];
            for (int j = 0; j < row.length; j++) {
                int num = row[j];
                int cellIndex = (i * mapWidth) + j;
                JLabel cell = cells.get(cellIndex);
                cell.setText(num != 0 ? Integer.toString(num) : "");
                Color decodedColor;
                try {
                    decodedColor = Color.decode(theme.getOrDefault(num, "#FFFFFF"));
                } catch (Exception e) {
                    decodedColor = Color.WHITE;
                }

                if (isAnimsEnabled) {
                    GameUtils.setCellStyle(cell, decodedColor, () -> {
                    	tempAnimatedCellsCount++;
                    	if (tempAnimatedCellsCount == allCellsCount) {
                    		tempAnimatedCellsCount = 0;
                    		isGameRunning = true;
                    	}
                    });
                } else {
                	cell.setBackground(decodedColor);
                }
                cell.setForeground(ThemeManager.getTextColor(decodedColor));
            }
        }
    }

    /**
     * Updates statistics
     */
    private void updateStats() {
    	gameManager.updateStats(score, calculateBiggestCell());
    }

    /**
     * Calculates biggest cell
     * It also changes game progress bar
     * @return Biggest cell
     */
    private int calculateBiggestCell() {
    	int[] result = mainGameMap.calculateAllCellsUsedCellsAndBiggestCell();
    	if (result.length == 3) {
    		int allCells = result[0], usedCells = result[1], highestCell = result[2];
        	gameManager.setGameProgress(allCells, usedCells);
        	return highestCell;
    	} else {
    		return 0;
    	}
    }

    /**
     * Adds score
     * @param res Score to add
     */
    public void addScore(int res) {
    	score += res;
    }

    /**
     * Constructor
     * Map is being initialized like this: int[h][w] (that's because all nested arrays in the map are the rows)
     * @param w Map width
     * @param h Map height
     * @param presetMap Preset map to set
     * @param presetScore Preset score to set
     * @param themeManager Theme manager
     * @param gameManager Game manager
     */
    public Game(int w, int h, int[][] presetMap, int presetScore, ThemeManager themeManager, GameManager gameManager) throws Exception {
        mapWidth = w;
        mapHeight = h;
        score = presetScore;

        this.themeManager = themeManager;
        this.gameManager = gameManager;

        mainGameMap = new GameMap(mapWidth, mapHeight, presetMap, this::addScore);
        autoplayManager = new AutoplayManager(this);
    }

    /**
     * Initializes map
     * @param panel Main game panel (where are the cells located)
     * @param addNewCells Add new cells (true) or not (false)
     */
    public void initGame(JPanel panel, boolean addNewCells) {
        mainPanel = panel;
        mainPanel.setLayout(new GridLayout(mapHeight, mapWidth, 2, 2));
        prepareMapUI();
        if (addNewCells) {
            mainGameMap.addNewCell(true);
            mainGameMap.addNewCell(true);
        }
        renderMap();
        updateStats();
    }

    /**
     * On game over
     */
    private void gameOver() {
    	isGameOver = true;
        for (JLabel cell : cells) {
            Color color = cell.getBackground();
            int num = (color.getRed() + color.getBlue() + color.getGreen()) / 3;
            Color newColor = new Color(num, num, num);
            cell.setBackground(newColor);
            cell.setForeground(ThemeManager.getTextColor(newColor));
        }
        JOptionPane.showMessageDialog(null, "Game over");
    }

    /**
     * On undo
     */
    public void undo() {
        if (canUndo && undoMap != null) {
            isGameRunning = true;
            isGameOver = false;
            canUndo = false;
            score = undoScore;
            mainGameMap.replaceMap(undoMap);
            renderMap();
        }
    }


    /**
     * Interprets events
     * @param event Up, down, left, right
     */
    public void passEvent(MoveEvent event) {
        if (isGameRunning) {
        	GameMap tempMap = mainGameMap.clone();
            int tempScore = score;

            mainGameMap.makeMove(event);

            boolean isNoMoves = !mainGameMap.canMove();
            boolean mapEquals = mainGameMap.equals(tempMap);

            mainGameMap.addNewCell(!isNoMoves && !mapEquals);

            renderMap();
            updateStats();

            if (isNoMoves) {
                isGameRunning = false;
                gameOver();
            } else {
                // Undo
                undoMap = tempMap;
                undoScore = tempScore;
                canUndo = true;
            }
        }
    }

    // Getter for score
    public int getScore() {
        return score;
    }

    // Getter for mapWidth
    public int getMapWidth() {
        return mapWidth;
    }

    // Getter from mainGameMap
    public GameMap getMainGameMap() {
		return mainGameMap;
	}

	// Getter for mapHeight
    public int getMapHeight() {
        return mapHeight;
    }

    // Getter for autoplayManager
	public AutoplayManager getAutoplayManager() {
		return autoplayManager;
	}

	// Getter for isGameOver
	public boolean isGameOver() {
		return isGameOver;
	}

	// Getter for isGameRunning
	public boolean isGameRunning() {
		return isGameRunning;
	}
}
