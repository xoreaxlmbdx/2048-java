package com.game2048.themeManager;

import java.awt.*;
import java.util.*;
import java.util.stream.Collectors;

public class ThemeManager {
    //================================================================================
    // Fields
    //================================================================================

	/**
	 * Current theme
	 */
    private HashMap<Integer, String> currentTheme;

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Main constructor
     * @param theme Theme
     */
    public ThemeManager(HashMap<Integer, String> theme) {
        currentTheme = theme;
        fixTheme();
    }

    /**
     * Get text color for background
     * @param backgroundColor Background color
     * @return Text color for this background
     */
    public static Color getTextColor(Color backgroundColor) {
        boolean isBlack = ((backgroundColor.getRed() + backgroundColor.getGreen() + backgroundColor.getBlue()) / 3) > 128;
        return isBlack ? Color.BLACK : Color.WHITE;
    }

    /**
     * Fixes theme
     */
    private void fixTheme() {
        ArrayList<Integer> defaultCells = new ArrayList<>(Arrays.asList(2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048));
        String defaultColor = String.format("#%s", Integer.toHexString(Color.WHITE.getRGB()).substring(2));
        Set<Integer> keys = currentTheme.keySet().stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new));
        for (int key : keys) {
            if (!defaultCells.contains(key)) {
                currentTheme.remove(key);
            }
        }
        for (int cell : defaultCells) {
            if (!currentTheme.containsKey(cell)) {
                currentTheme.put(cell, defaultColor);
            }
        }
    }

    //================================================================================
    // Getters and setters
    //================================================================================

    // Getter for currentTheme
    public HashMap<Integer, String> getCurrentTheme() {
        fixTheme();
        return currentTheme;
    }

    // Setter for currentTheme
    public void setCurrentTheme(HashMap<Integer, String> currentTheme) {
        this.currentTheme = currentTheme;
    }
}
