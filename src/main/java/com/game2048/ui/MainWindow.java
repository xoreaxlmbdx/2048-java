package com.game2048.ui;

import javax.swing.*;

import com.game2048.GameManager;
import com.game2048.game.AutoplayMode;

import java.awt.*;
import java.awt.event.WindowEvent;
import java.time.Duration;

public class MainWindow extends JFrame {
    //================================================================================
    // Main fields
    //================================================================================

	/**
	 * Score label
	 */
    private final JLabel scoreLabel;
    /**
     * Game panel
     */
    private final JPanel gamePanel;
    /**
     * Game progress bar
     */
    private final JProgressBar gameProgressBar = new JProgressBar();
    /**
     * Game manager
     */
    private final GameManager gameManager;
    /**
     * Map width and map height
     */
    private final int mapWidth, mapHeight;

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Creates menu bar
     * @return New menu bar
     */
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Game menu
        // Section 1
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameBtn = new JMenuItem("New game");
        JMenuItem loadGameBtn = new JMenuItem("Load game");
        JMenuItem exportGameBtn = new JMenuItem("Export game");
        // Section 2
        JMenuItem undoBtn = new JMenuItem("Undo");
        JMenuItem editGameBtn = new JMenuItem("Edit game");
        JMenuItem settingsBtn = new JMenuItem("Settings");
        // Section 3
        JMenu autoplayMenu = new JMenu("Autoplay");
        JRadioButtonMenuItem randomPlayRadioBtn = new JRadioButtonMenuItem("Random");
        randomPlayRadioBtn.setActionCommand(randomPlayRadioBtn.getText());
        randomPlayRadioBtn.setSelected(true);
        JRadioButtonMenuItem circlePlayRadioBtn = new JRadioButtonMenuItem("Circle");
        circlePlayRadioBtn.setActionCommand(circlePlayRadioBtn.getText());

        JMenuItem autoplayStartBtn = new JMenuItem("Start");
        JMenuItem autoplayStopBtn = new JMenuItem("Stop");

        ButtonGroup autoplayBtnsGroup = new ButtonGroup();
        autoplayBtnsGroup.add(randomPlayRadioBtn);
        autoplayBtnsGroup.add(circlePlayRadioBtn);

        autoplayMenu.add(randomPlayRadioBtn);
        autoplayMenu.add(circlePlayRadioBtn);
        autoplayMenu.addSeparator();
        autoplayMenu.add(autoplayStartBtn);
        autoplayMenu.add(autoplayStopBtn);

        newGameBtn.setAccelerator(KeyStroke.getKeyStroke("control N"));
        loadGameBtn.setAccelerator(KeyStroke.getKeyStroke("control O"));
        exportGameBtn.setAccelerator(KeyStroke.getKeyStroke("control S"));
        undoBtn.setAccelerator(KeyStroke.getKeyStroke("control Z"));
        editGameBtn.setAccelerator(KeyStroke.getKeyStroke("control E"));

        newGameBtn.addActionListener(e -> gameManager.newGameDialog());
        loadGameBtn.addActionListener(e -> gameManager.loadGameDialog());
        exportGameBtn.addActionListener(e -> gameManager.exportGameDialog());
        undoBtn.addActionListener(e -> gameManager.undo());
        editGameBtn.addActionListener(e -> gameManager.openGameEditor());
        settingsBtn.addActionListener(e -> gameManager.openAppSettings());

        autoplayStartBtn.addActionListener(e -> {
        	String cmd = autoplayBtnsGroup.getSelection().getActionCommand();
        	if (cmd != null) {
        		AutoplayMode mode = AutoplayMode.valueOf(cmd);
        		gameManager.startAutoplay(mode);
        	}
        });
        autoplayStopBtn.addActionListener(e -> gameManager.stopAutoplay());

        gameMenu.add(newGameBtn);
        gameMenu.add(loadGameBtn);
        gameMenu.add(exportGameBtn);
        gameMenu.addSeparator();
        gameMenu.add(undoBtn);
        gameMenu.add(editGameBtn);
        gameMenu.add(settingsBtn);
        gameMenu.addSeparator();
        gameMenu.add(autoplayMenu);

        menuBar.add(gameMenu);

        // Additional buttons
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

        JButton newGameBtnAdditional = new JButton("New game");
        newGameBtnAdditional.setFocusable(false);
        JButton undoBtnAdditional = new JButton("Undo");
        undoBtnAdditional.setFocusable(false);

        newGameBtnAdditional.addActionListener(e -> gameManager.newGameDialog());
        undoBtnAdditional.addActionListener(e -> gameManager.undo());

        panel.add(newGameBtnAdditional);
        panel.add(undoBtnAdditional);

        JPanel progressBarContainer = new JPanel(new BorderLayout());
        gameProgressBar.setStringPainted(true);
        progressBarContainer.add(gameProgressBar, BorderLayout.CENTER);
        panel.add(progressBarContainer);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 5));

        menuBar.add(scrollPane);
        return menuBar;
    }

    /**
     * Updates window title
     * @param sessionTotalTime Total session time
     */
    public void updateTitle(long sessionTotalTime) {
    	Duration duration = Duration.ofMillis(sessionTotalTime);
    	long hours = duration.toHoursPart(), mins = duration.toMinutesPart(), secs = duration.toSecondsPart();
    	String timeStr = String.format("%02d:%02d:%02d", hours, mins, secs);

    	// In MB
    	long usedMemory = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);

    	setTitle(String.format("2048 (%sx%s) | %s | Used memory: %s MB", mapHeight, mapWidth, timeStr, usedMemory));
    }

    /**
     * Main constructor
     * @param mapWidth Map width
     * @param mapHeight Map height
     * @param gameManager Game manager
     */
    public MainWindow(int mapWidth, int mapHeight, GameManager gameManager) {
        super();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize((mapWidth * 100) + 40, (mapHeight * 100) + 185); // 100, 165
        setLocationRelativeTo(null);
        setResizable(false);

        this.gameManager = gameManager;
    	this.mapWidth = mapWidth;
    	this.mapHeight = mapHeight;

        // Main window components

        // Main frame panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // Score
        scoreLabel = new JLabel("0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Main game panel
        gamePanel = new JPanel();
        gamePanel.setBorder(BorderFactory.createLineBorder(Color.black));
        gamePanel.setBackground(Color.black);

        mainPanel.add(scoreLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(gamePanel);

        // Create menu bar
        setJMenuBar(createMenuBar());

        // Add main panel
        add(mainPanel);

        // Set frame visible
        setVisible(true);

        // On window closing
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(WindowEvent winEvt) {
            	gameManager.onExit();
            }
        });
    }

    //================================================================================
    // Getters and setters
    //================================================================================

    // Getter for scoreLabel
    public JLabel getScoreLabel() {
        return scoreLabel;
    }

    // Getter for gamePanel
    public JPanel getGamePanel() {
    	return gamePanel;
    }

    // Getter for gameProgressBar
	public JProgressBar getGameProgressBar() {
		return gameProgressBar;
	}
}
