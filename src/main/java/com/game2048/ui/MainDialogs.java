package com.game2048.ui;

import java.time.Duration;

import java.awt.*;
import javax.swing.*;

import com.game2048.AppSettings;
import com.game2048.GameManager;
import com.game2048.themeManager.LAFTheme;

public class MainDialogs {
	/**
	 * Opens new game dialog
	 * @return int[] { map width ; map height }
	 */
    public static int[] newGameDialog(int lastWidth, int lastHeight) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        gbc.weightx = 1.0;

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel widthSpinnerPanel = new JPanel(new GridBagLayout());

        JPanel heightSpinnerPanel = new JPanel(new GridBagLayout());
        heightSpinnerPanel.add(new JLabel("Height"), gbc);
        JSpinner heightSpinner = new JSpinner(new SpinnerNumberModel(lastHeight, 1, 15, 1));
        heightSpinnerPanel.add(heightSpinner, gbc);

        widthSpinnerPanel.add(new JLabel("Width"), gbc);
        JSpinner widthSpinner = new JSpinner(new SpinnerNumberModel(lastWidth, 1, 15, 1));
        widthSpinnerPanel.add(widthSpinner, gbc);

        panel.add(widthSpinnerPanel);
        panel.add(heightSpinnerPanel);

        int result = JOptionPane.showOptionDialog(null, panel, "New game",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, null, null);

        if (result == 0) {
            int w = (int) widthSpinner.getValue();
            int h = (int) heightSpinner.getValue();
            return new int[] {w, h};
        }
        return null;
    }

    /**
     * Opens settings dialog
     * @param gameManager Game manager
     * @param tempSettings Temporary settings (to apply changes)
     * @return Boolean false (don't save) or true (save)
     */
    public static boolean appSettingsDialog(GameManager gameManager, AppSettings tempSettings) {
    	// Values from temp settings
    	int highestScore = tempSettings.getHighestScore(), highestCell = tempSettings.getHighestCell();
    	LAFTheme currentLAF = tempSettings.getCurrentLAF();
    	boolean enableAnims = tempSettings.isEnableAnimations(), enableAutosave = tempSettings.isAutosaveGame();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 1;
        gbc.weightx = 1.0;

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel highestScorePanel = new JPanel(new GridBagLayout());
        JPanel highestCellPanel = new JPanel(new GridBagLayout());
        JPanel cellsAnimationPanel = new JPanel(new GridBagLayout());
        JPanel autosaveGamePanel = new JPanel(new GridBagLayout());
        JPanel lookAndFeelPanel = new JPanel(new GridBagLayout());
        JPanel themeConfigPanel = new JPanel(new GridBagLayout());
        JPanel totalTimePanel = new JPanel(new GridBagLayout());

        // Highest score
        highestScorePanel.add(new JLabel("Highest score"), gbc);

        JSpinner highestScoreSpinner = new JSpinner(new SpinnerNumberModel(highestScore, 0, Integer.MAX_VALUE, 1));

        highestScorePanel.add(highestScoreSpinner, gbc);

        // Highest cell
        highestCellPanel.add(new JLabel("Highest cell"), gbc);

        CellSpinnerModel highestCellModel = new CellSpinnerModel();
        JSpinner highestCellSpinner = new JSpinner(highestCellModel);
        highestCellSpinner.setEditor(new JSpinner.NumberEditor(highestCellSpinner, "#"));
        ((JSpinner.DefaultEditor) highestCellSpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);

        highestCellModel.setValue(highestCell);
        highestCellPanel.add(highestCellSpinner, gbc);

        // Animation of cells
        cellsAnimationPanel.add(new JLabel("Animation of cells"), gbc);

        JCheckBox enableAnimationCheckbox = new JCheckBox("Enable animations");
        enableAnimationCheckbox.setFont(new Font("Arial", Font.PLAIN, 12));
        enableAnimationCheckbox.setSelected(enableAnims);

        cellsAnimationPanel.add(enableAnimationCheckbox, gbc);

        // Autosave game
        autosaveGamePanel.add(new JLabel("Autosave game"), gbc);

        JCheckBox enableAutosaveCheckbox = new JCheckBox("Enable autosave");
        enableAutosaveCheckbox.setFont(new Font("Arial", Font.PLAIN, 12));
        enableAutosaveCheckbox.setSelected(enableAutosave);

        autosaveGamePanel.add(enableAutosaveCheckbox, gbc);

        // Look and feel
        lookAndFeelPanel.add(new JLabel("Look and feel"), gbc);

        JComboBox<LAFTheme> lafComboBox = new JComboBox<>(LAFTheme.values());
        lafComboBox.setSelectedItem(currentLAF);

        lookAndFeelPanel.add(lafComboBox, gbc);

        // Theme configuration
        themeConfigPanel.add(new JLabel("Theme"), gbc);
        JButton themeConfigBtn = new JButton("Open theme configuration");
        themeConfigPanel.add(themeConfigBtn, gbc);

        themeConfigBtn.addActionListener(e -> gameManager.openThemeConfiguration());

        // Total time in game
        totalTimePanel.add(new JLabel("Total time in game"), gbc);
        JLabel totalTimeLabel = new JLabel("", SwingConstants.CENTER);
        totalTimeLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 36));
        totalTimeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        totalTimePanel.add(totalTimeLabel, gbc);

        panel.add(highestScorePanel);
        panel.add(highestCellPanel);
        panel.add(cellsAnimationPanel);
        panel.add(autosaveGamePanel);
        panel.add(lookAndFeelPanel);
        panel.add(themeConfigPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(totalTimePanel);

        // Total time update timer
        Timer totalTimeTimer = new Timer(500, e -> {
        	long totalTime = gameManager.calculateTotalTimeInGame();
        	Duration duration = Duration.ofMillis(totalTime);
        	long hours = duration.toHoursPart(), mins = duration.toMinutesPart(), secs = duration.toSecondsPart();
        	totalTimeLabel.setText(String.format("<html><b>%02d</b>:<b>%02d</b>:<b>%02d</b></html>", hours, mins, secs));
        });
        totalTimeTimer.setInitialDelay(0);
        totalTimeTimer.start();

        Dimension size = panel.getPreferredSize();
        panel.setPreferredSize(new Dimension(size.width, size.height + 50));

        int result = JOptionPane.showOptionDialog(null, panel, "Settings",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, null, null);


        totalTimeTimer.stop();

        if (result == 0) {
        	int newHighestScore = (int) highestScoreSpinner.getValue();

        	int rawHighestCell = highestCellModel.currentCellValue;
        	int newHighestCell = (int)Math.round(rawHighestCell == 0 ? 0 : Math.pow(2, rawHighestCell));

        	// Set values to temp settings
        	tempSettings.setHighestScore(newHighestScore);
        	tempSettings.setHighestCell(newHighestCell);
        	tempSettings.setEnableAnimations(enableAnimationCheckbox.isSelected());
        	tempSettings.setAutosaveGame(enableAutosaveCheckbox.isSelected());

        	// Look and feel
            LAFTheme newLaf = (LAFTheme) lafComboBox.getSelectedItem();
            if (currentLAF != newLaf) {
            	tempSettings.setCurrentLAF(newLaf);
            	JOptionPane.showMessageDialog(null, "Look and feel will be changed after restart", "Look and feel", JOptionPane.INFORMATION_MESSAGE);
            }

        	return true;
        }
        return false;
    }
}
