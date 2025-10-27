package com.game2048;

import com.game2048.themeManager.DefaultThemes;
import com.game2048.themeManager.LAFTheme;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;

public class AppSettings {
    //================================================================================
    // Fields
    //================================================================================

	/**
	 * Current theme
	 */
    private HashMap<Integer, String> currentTheme;
    /**
     * Highest score
     */
    private int highestScore;
    /**
     * Highest cell
     */
    private int highestCell;
    /**
     * Current look and feel
     */
    private LAFTheme currentLAF;
    /**
     * Enable animations (true) or not (false)
     */
    private boolean enableAnimations;
    /**
     * Total time (in milliseconds)
     */
    private long totalTimeInGame;
    /**
     * Autosave a game (true) or not (false)
     */
    private boolean autosaveGame;

    //================================================================================
    // Constructor
    //================================================================================

    /**
     * Main constructor
     */
    public AppSettings() {
        currentTheme = DefaultThemes.CLASSIC_THEME_1;
        highestScore = 0;
        highestCell = 0;
        totalTimeInGame = 0;
        currentLAF = LAFTheme.Ocean;
        enableAnimations = true;
        autosaveGame = true;
    }

    //================================================================================
    // Other
    //================================================================================

    /**
     * To JSON / from JSON
     */
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Convert settings to JSON
     * @return Settings in JSON format
     */
    public String toJson() throws Exception {
        return objectMapper.writeValueAsString(this);
    }

    /**
     * Get settings from JSON
     * @param json Settings in JSON format
     * @return Parsed settings
     */
    public static AppSettings fromJson(String json) throws Exception {
        return objectMapper.readValue(json, AppSettings.class);
    }

    //================================================================================
    // Getters and setters
    //================================================================================

    public HashMap<Integer, String> getCurrentTheme() {
        return currentTheme;
    }

    public void setCurrentTheme(HashMap<Integer, String> currentTheme) {
        this.currentTheme = currentTheme;
    }

	public int getHighestScore() {
		return highestScore;
	}

	public void setHighestScore(int highestScore) {
		this.highestScore = highestScore;
	}

	public int getHighestCell() {
		return highestCell;
	}

	public void setHighestCell(int highestCell) {
		this.highestCell = highestCell;
	}

	public long getTotalTimeInGame() {
		return totalTimeInGame;
	}

	public void setTotalTimeInGame(long totalTimeInGame) {
		this.totalTimeInGame = totalTimeInGame;
	}

	public LAFTheme getCurrentLAF() {
		return currentLAF;
	}

	public void setCurrentLAF(LAFTheme currentLAF) {
		this.currentLAF = currentLAF;
	}

	public boolean isEnableAnimations() {
		return enableAnimations;
	}

	public void setEnableAnimations(boolean enableAnimations) {
		this.enableAnimations = enableAnimations;
	}

	public boolean isAutosaveGame() {
		return autosaveGame;
	}

	public void setAutosaveGame(boolean autosaveGame) {
		this.autosaveGame = autosaveGame;
	}
}
