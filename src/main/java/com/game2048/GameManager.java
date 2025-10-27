package com.game2048;

import com.game2048.game.AutoplayMode;
import com.game2048.game.Game;
import com.game2048.game.MoveEvent;
import com.game2048.themeManager.LAFTheme;
import com.game2048.themeManager.ThemeManager;
import com.game2048.ui.*;
import com.game2048.utils.GeneralUtils;
import com.game2048.utils.SettingsUtils;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.game2048.utils.GeneralUtils.showExceptionMessage;

public class GameManager {
    //================================================================================
    // Fields
    //================================================================================

	/**
	 * Current game
	 */
    private Game game;
    /**
     * Current mainWindow
     */
    private MainWindow mainWindow;
    /**
     * Current key event dispatcher
     */
    private KeyEventDispatcher mainKeyEventDispatcher;
    /**
     * Current theme manager
     */
    private final ThemeManager themeManager;
    /**
     * Current app settings
     */
    private AppSettings appSettings;
    /**
     * Time (in milliseconds) when app started
     * For total time statistics
     */
    private final long appStartTime;

	/**
	 * Autosaved game path (".autosave.2048" in the root directory of game)
	 */
    static final Path AUTOSAVED_GAME_PATH = Path.of("./.autosave.2048");

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Starts new game
     * @param mapWidth Map width
     * @param mapHeight Map height
     * @param presetMap Preset map to set
     * @param presetScore Preset score to set
     * @param addNewCells Add new cells (true) or not (false)
     */
    public void newGame(int mapWidth, int mapHeight, int[][] presetMap, int presetScore, boolean addNewCells) throws Exception {
        // Closing old window if it exists
        if (mainWindow != null) {
            mainWindow.dispose();
        }
        // Stopping autoplay if game exists
        if (game != null) {
        	game.getAutoplayManager().stopAutoplay();
        }
        // Removing old key dispatcher if it exists
        if (mainKeyEventDispatcher != null) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(mainKeyEventDispatcher);
        }

        // Creating game
        game = new Game(mapWidth, mapHeight, presetMap, presetScore, themeManager, this);
        // Creating main window

        mainWindow = new MainWindow(mapWidth, mapHeight, this);

        // Updates session total time in mainWindows' title
        Timer totalSessionTimeTimer = new Timer(500, e -> mainWindow.updateTitle(System.currentTimeMillis() - appStartTime));
        totalSessionTimeTimer.setInitialDelay(0);
        totalSessionTimeTimer.start();

        // Initializing game
        SwingUtilities.invokeLater(() -> game.initGame(mainWindow.getGamePanel(), addNewCells));
        updateMainScore();

        mainKeyEventDispatcher = e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP, KeyEvent.VK_W: game.passEvent(MoveEvent.Up); break;
                    case KeyEvent.VK_DOWN, KeyEvent.VK_S: game.passEvent(MoveEvent.Down); break;
                    case KeyEvent.VK_LEFT, KeyEvent.VK_A: game.passEvent(MoveEvent.Left); break;
                    case KeyEvent.VK_RIGHT, KeyEvent.VK_D: game.passEvent(MoveEvent.Right); break;
                }
            }
            return false;
        };

        // Listening for arrows
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(mainKeyEventDispatcher);
    }

    /**
     * Updates statistics (game score and biggest cell on the map)
     * @param score Game score
     * @param biggestCell Biggest cell on the map
     */
    public void updateStats(int score, int biggestCell) {
    	int highestScore = appSettings.getHighestScore();
    	int highestCell = appSettings.getHighestCell();
    	if (score > highestScore) {
    		appSettings.setHighestScore(score);
    	}
    	if (biggestCell > highestCell) {
    		appSettings.setHighestCell(biggestCell);
    	}
    	updateMainScore();
    }

    /**
     * Sets game progress
     * @param allCells All cells on the map
     * @param usedCells Only used cells (not empty) on the map
     */
    public void setGameProgress(int allCells, int usedCells) {
    	JProgressBar progressBar = mainWindow.getGameProgressBar();
    	progressBar.setMaximum(allCells);
    	progressBar.setValue(usedCells);
    	float percent = ((float) usedCells / (float) allCells) * 100;
    	progressBar.setString(Math.round(percent) + "%");
    }

    /**
     * Updates main score
     */
    private void updateMainScore() {
    	int mainScore = game.getScore();
    	int highestScore = appSettings.getHighestScore();
    	int highestCell = appSettings.getHighestCell();
    	int mainScoreSize = 48;
    	int highestValuesSize = 12;
    	mainWindow.getScoreLabel().setText(String.format(
    			"<html><center><span style='font-size:%spx'><b><%s</b></span><br>"
    			+ "<span style='font-size:%spx'>Highest score: <b>%s</b><br>"
    			+ "Highest cell: <b>%s</b></span></center></html>",
    					mainScoreSize, mainScore, highestValuesSize, highestScore, highestCell));
    }

    /**
     * Returns total time in game
     * @return Time in milliseconds
     */
    public long calculateTotalTimeInGame() {
    	long totalSessionTime = System.currentTimeMillis() - appStartTime;
    	return appSettings.getTotalTimeInGame() + totalSessionTime;
    }

    /**
     * On exit
     */
    public void onExit() {
    	appSettings.setTotalTimeInGame(calculateTotalTimeInGame());

    	// Save settings
    	saveSettings();
    	// Autosave game
    	if (appSettings.isAutosaveGame()) {
    		autosaveGameToFile();
    	}
    }

    /**
     * On undo
     */
    public void undo() {
    	game.undo();
        updateMainScore();
    }

    /**
     * Converts the game to a string.<p>
	 * The first line is the game score: score:[SCORE]<p>
	 * Other lines is the rows separated by \n: [ROW]\n[ROW]\n[ROW]\n[ROW]<p>
	 * The row is the cells separated by whitespace: [CELL] [CELL] [CELL] [CELL]<p>
	 * The cell is a number (NOT the cell value), that can be either 0 or a power of 2 (e.g. 2^[NUMBER])<p>
	 * I did that because the cell can be easily restored from this number<p>
	 * For example: cell "4" will be stored as 2 (2^2 = 4), cell "128" will be stored as 7 (2^7 = 128)<p>
	 * Cell "0" will be stored as 0, and it always will be "0". That's because 2^0 = 1 => 2^0 != 0<p>
	 * Example:<p>
	 * <pre>
	 *  score:12328
	 *	5 3 2 3
	 *	1 2 5 2
	 *	4 11 4 1
	 *	1 2 1 2
	 * </pre>
	 *
     * @return Game as string
     */
    private String exportGameToString() {
        int[][] map = game.getMainGameMap().getMainMap();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("score:").append(game.getScore()).append("\n");
        for (int[] row : map) {
            StringBuilder rowStringBuilder = new StringBuilder();
            for (int cell : row) {
                int num = cell == 0 ? cell : (int) (Math.log(cell) / Math.log(2));
                rowStringBuilder.append(num).append(" ");
            }
            stringBuilder.append(rowStringBuilder.toString().trim()).append("\n");
        }
        return stringBuilder.toString().trim();
    }

    /**
     * Loads game from string
     * @param content Game as string
     */
    private void loadGameFromString(String content) throws Exception {
        ArrayList<int[]> parsedRowsList = new ArrayList<>();

        int parsedScoreNumber = 0;
        int rowLength = 0;

        boolean foundFirstLine = false;
        boolean foundRowLength = false;

        // Splits the string into lines
        String[] lines = content.trim().lines().toArray(String[]::new);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            // If the line is the first line in the string
            if (i == 0) {
                foundFirstLine = true;
                // Splits the first line into two parts with ":"
                String[] split = line.split(":");
                // If there's only two elements in this split and first element is "score" and second is integer
                if (split.length == 2) {
                    if (split[0].equals("score")) {
                        String scoreString = split[1];
                        // Parsing integer
                        try {
                            parsedScoreNumber = Integer.parseInt(scoreString);
                        } catch (Exception e) {
                            throw new Exception(String.format("[Line %s]: Score number firstLine.split[1] is invalid (\"%s\") (expected int)", i, scoreString));
                        }
                    } else {
                        throw new Exception(String.format("[Line %s]: firstLine.split()[0] is \"%s\" (expected \"score\")", i, split[0]));
                    }
                } else {
                    throw new Exception(String.format("[Line %s]: firstLine.split() length is %s (expected 2)", i, split.length));
                }
            // Processing other lines
            } else {
                // Splits the line into raw row with whitespace
                String[] split = line.split(" ");
                ArrayList<Integer> rawRow = new ArrayList<>();
                // Parsing integers in row
                for (int j = 0; j < split.length; j++) {
                    String cellString = split[j];
                    try {
                        int parsedCell = Integer.parseInt(cellString);
                        rawRow.add(parsedCell);
                    } catch (Exception e) {
                        throw new Exception(String.format("[Line %s]: Cell [%s] is invalid (\"%s\") (expected int)", i, j, cellString));
                    }
                }
                // Now if the rowLength isn't set, the rowLength will be the length of the first row in string
                if (foundRowLength) {
                    if (rawRow.size() != rowLength) {
                        throw new Exception(String.format("[Line %s]: Row length is invalid (%s) (expected %s)", i, rawRow.size(), rowLength));
                    }
                } else {
                    foundRowLength = true;
                    rowLength = rawRow.size();
                }
                // Converting raw row into array and adding it to rows ArrayList
                parsedRowsList.add(rawRow.stream().mapToInt(val -> val).toArray());
            }
        }

        if (foundFirstLine) {
            if (!parsedRowsList.isEmpty()) {
                // Creating normal map from parsed
                int[][] parsedMap = new int[parsedRowsList.size()][rowLength];
                for (int i = 0; i < parsedRowsList.size(); i++) {
                    int[] row = parsedRowsList.get(i);
                    if (row.length == rowLength) {
                        parsedMap[i] = Arrays.stream(row).map(num -> num == 0 ? num : ((int) Math.pow(2, num))).toArray();
                    } else {
                        throw new Exception(String.format("Row %s size is invalid (%s) (expected %s)", i, row.length, rowLength));
                    }
                }
                // Creating new game
                newGame(rowLength, parsedMap.length, parsedMap, parsedScoreNumber, false);
            } else {
                throw new Exception(String.format("File (length: %s, lines: %s) is incomplete (parsedRowsList is empty)", content.length(), lines.length));
            }
        } else {
            throw new Exception(String.format("Unable to parse this file (length: %s, lines: %s)", content.length(), lines.length));
        }
    }

    //================================================================================
    // Dialogs
    //================================================================================

    /**
     * Opens new game dialog
     */
    public void newGameDialog() {
    	int[] dialogResult = MainDialogs.newGameDialog(game.getMapWidth(), game.getMapHeight());
    	if (dialogResult != null && dialogResult.length == 2) {
    		int w = dialogResult[0], h = dialogResult[1];
    		try {
    			newGame(w, h, new int[h][w], 0, true);
    		} catch (Exception e) {
    			GeneralUtils.showExceptionMessage("Couldn't create new game", e);
    		}
    	}
    }

    /**
     * Export game to a file dialog
     */
    public void exportGameDialog() {
        JFileChooser fileChooser = new JFileChooser("./");
        if (fileChooser.showSaveDialog(mainWindow) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.writeString(fileChooser.getSelectedFile().toPath(), exportGameToString());
            } catch (Exception e) {
            	showExceptionMessage("Error saving file", e);
            }
        }
    }

    /**
     * Load game from a file dialog
     */
    public void loadGameDialog() {
        JFileChooser fileChooser = new JFileChooser("./");
        if (fileChooser.showOpenDialog(mainWindow) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
            	loadGameFromFile(file.toPath());
            } catch (Exception e) {
            	showExceptionMessage("Error while loading game from a file", e);
			}
        }
    }

    /**
     * Opens game editor dialog
     */
    public void openGameEditor() {
        try {
        	GameEditorDialog gameEditorDialog = new GameEditorDialog(game.getMapWidth(), game.getMapHeight(),
        			game.getMainGameMap().getMainMap(), game.getScore(), mainWindow, themeManager);
        	if (gameEditorDialog.updateGame) {
	            newGame(gameEditorDialog.mapWidth, gameEditorDialog.mapHeight, gameEditorDialog.generateMainMap(), gameEditorDialog.score, false);
	    	}
        } catch (Exception e) {
        	GeneralUtils.showExceptionMessage("Error", e);
        }
    }

    /**
     * Opens settings dialog
     */
    public void openAppSettings() {
    	AppSettings tempSettings = new AppSettings();
    	tempSettings.setHighestScore(appSettings.getHighestScore());
    	tempSettings.setHighestCell(appSettings.getHighestCell());
    	tempSettings.setCurrentLAF(appSettings.getCurrentLAF());
    	tempSettings.setEnableAnimations(appSettings.isEnableAnimations());
    	tempSettings.setAutosaveGame(appSettings.isAutosaveGame());

    	boolean isSave = MainDialogs.appSettingsDialog(this, tempSettings);
    	if (isSave) {
    		appSettings.setHighestScore(tempSettings.getHighestScore());
    		appSettings.setHighestCell(tempSettings.getHighestCell());
    		appSettings.setCurrentLAF(tempSettings.getCurrentLAF());
    		appSettings.setEnableAnimations(tempSettings.isEnableAnimations());
    		appSettings.setAutosaveGame(tempSettings.isAutosaveGame());
    		updateMainScore();
    	}
    }

    /**
     * Opens theme configuration dialog
     */
    public void openThemeConfiguration() {
        try {
            ThemeConfigurationDialog themeConfigurationDialog = new ThemeConfigurationDialog(mainWindow, themeManager);
            if (themeConfigurationDialog.updateTheme) {
            	themeManager.setCurrentTheme(themeConfigurationDialog.currentTheme);
                saveTheme();
                game.renderMap();
            }
        } catch (Exception e) {
            showExceptionMessage("Error", e);
        }
    }

    //================================================================================
    // Other
    //================================================================================


    private void loadGameFromFile(Path filePath) throws Exception {
        try {
            String content = Files.readString(filePath);
            try {
                loadGameFromString(content);
            } catch (Exception ex) {
            	throw new Exception("Error parsing file: " + ex.getMessage());
            }
        } catch (Exception e) {
        	throw new Exception("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Saves settings
     */
    public void saveSettings() {
        try {
            SettingsUtils.writeSettings(appSettings.toJson());
        } catch (Exception e) {
            showExceptionMessage("Error while writing settings", e);
        }
    }

    /**
     * Saves theme
     */
    private void saveTheme() {
        HashMap<Integer, String> currentTheme = themeManager.getCurrentTheme();
        appSettings.setCurrentTheme(currentTheme);
        saveSettings();
    }

    /**
     * Fixes application settings
     */
    private void fixAppSettings() {
    	int highestScore = appSettings.getHighestScore();
    	int highestCell = appSettings.getHighestCell();
    	if (highestScore < 0) {
    		appSettings.setHighestScore(0);
    	}
    	if (highestCell < 0) {
    		appSettings.setHighestCell(0);
    	}
    	// If "highestCell" isn't a power of two
    	if  (!((highestCell > 0) && ((highestCell & (highestCell - 1)) == 0))) {
    		appSettings.setHighestCell(0);
    	}
    }


    /**
     * Starts autoplay with selected mode
     * @param autoplayMode Selected mode
     */
    public void startAutoplay(AutoplayMode autoplayMode) {
    	game.getAutoplayManager().startAutoplay(autoplayMode);
    }

    /**
     * Stops autoplay
     */
    public void stopAutoplay() {
    	game.getAutoplayManager().stopAutoplay();
    }

    /**
     * Is animations enabled
     * @return Enabled (true) or not (false)
     */
    public boolean isAnimationsEnabled() {
    	return appSettings.isEnableAnimations();
    }

    /**
     * Autosaves game to a file
     */
    private void autosaveGameToFile() {
    	try {
    		Files.writeString(AUTOSAVED_GAME_PATH, exportGameToString());
    	} catch (Exception e) {
			showExceptionMessage("Error while autosaving game to a file", e);
		}
    }

    //================================================================================
    // Init
    //================================================================================

    /**
     * Initializes application settings
     */
    private void initAppSettings() {
    	appSettings = new AppSettings();
        try {
        	appSettings = AppSettings.fromJson(SettingsUtils.readSettings());
        } catch (Exception e) {
            showExceptionMessage("Error while reading settings", e);
        }
        fixAppSettings();
    }

    /**
     * Applies look and feel
     * @param currentLAF Current look and feel
     */
    private void applyCurrentLAF(LAFTheme currentLAF) {
    	LookAndFeel laf = null;

    	switch (currentLAF) {
			case Ocean:
		    	JFrame.setDefaultLookAndFeelDecorated(true);
		    	MetalLookAndFeel.setCurrentTheme(new OceanTheme());
		    	laf = new MetalLookAndFeel();
				break;

			case Steel:
				JFrame.setDefaultLookAndFeelDecorated(true);
				MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
				laf = new MetalLookAndFeel();
				break;

			case Nimbus:
				laf = new NimbusLookAndFeel();
				break;

			case Modern:
				System.setProperty("flatlaf.menuBarEmbedded", "false");
		    	JFrame.setDefaultLookAndFeelDecorated(true);
				FlatLightLaf.setup();
				break;

			default:
				break;
		}

    	if (laf != null) {
    	    try {
    			UIManager.setLookAndFeel(laf);
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    	}
    }

    /**
     * Initializes default game with 4x4 map
     */
    private void defaultGameInit() {
        int w = 4, h = 4;
        try {
        	newGame(w, h, new int[h][w], 0, true);
        } catch (Exception e) {
        	showExceptionMessage("Couldn't create new game", e);
        }
    }

    /**
     * Loads autosaved game
     */
    private void loadAutosavedGame() {
    	if (Files.exists(AUTOSAVED_GAME_PATH)) {
            try {
            	loadGameFromFile(AUTOSAVED_GAME_PATH);
            } catch (Exception e) {
            	showExceptionMessage("Error while loading autosaved game from a file", e);
            	defaultGameInit();
    		}
    	} else {
    		defaultGameInit();
    	}
    }

    /**
     * Main constructor
     */
    public GameManager() {
    	appStartTime = System.currentTimeMillis();
        initAppSettings();
        applyCurrentLAF(appSettings.getCurrentLAF());
        themeManager = new ThemeManager(appSettings.getCurrentTheme());
        if (appSettings.isAutosaveGame()) {
        	loadAutosavedGame();
        } else {
        	defaultGameInit();
        }
    }
}
