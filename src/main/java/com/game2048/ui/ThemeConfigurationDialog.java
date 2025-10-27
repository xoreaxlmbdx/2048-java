package com.game2048.ui;

import javax.swing.*;

import com.game2048.themeManager.DefaultThemes;
import com.game2048.themeManager.ThemeManager;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.*;
import java.util.stream.Collectors;

public class ThemeConfigurationDialog extends JDialog {
    //================================================================================
    // Main fields
    //================================================================================

	/**
	 * Main panel
	 */
    private final JPanel mainPanel;
    /**
     * Current theme
     */
    public HashMap<Integer, String> currentTheme;
    /**
     * Cells buttons in UI
     */
    private final HashMap<Integer, JButton> themeCellsButtons = new HashMap<>();
    /**
     * Apply changes to theme (true) or not (false)
     */
    public boolean updateTheme = false;

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Loads cells buttons
     */
    private void loadCellsButtons() {
        // Sorts keys
        Set<Integer> keys = currentTheme.keySet().stream().sorted().collect(Collectors.toCollection(LinkedHashSet::new));
        for (int cell : keys) {
            JPanel testRow = new JPanel(new GridLayout(1, 2, 25, 0));
            JLabel label = new JLabel(String.format("<html>Cell <b>%s</b></html>", cell), SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.PLAIN, 32));
            testRow.add(label);
            JButton btn = new JButton();

            // On click
            btn.addActionListener(e -> {
                Color newColor = JColorChooser.showDialog(this, "Choose a color for " + cell, decodeCellColor(cell));
                if (newColor != null) {
                    currentTheme.put(cell, colorToHex(newColor));
                    renderCellsButtons();
                }
            });

            testRow.add(btn);
            themeCellsButtons.put(cell, btn);
            mainPanel.add(testRow);
            mainPanel.add(Box.createVerticalStrut(5));
        }
        renderCellsButtons();
    }

    /**
     * Converts Color to hexadecimal format
     * @param color Color
     * @return Color in hexadecimal format
     */
    private String colorToHex(Color color) {
        return "#" + Integer.toHexString(color.getRGB()).substring(2);
    }

    /**
     * Decodes cell color from hexadecimal format to Color
     * @param cell Cell number (from 2 to 2048) in currentTheme
     * @return Cell color
     */
    private Color decodeCellColor(int cell) {
        Color decodedColor;
        try {
            decodedColor = Color.decode(currentTheme.getOrDefault(cell, "#FFFFFF"));
        } catch (Exception e) {
            decodedColor = Color.WHITE;
            currentTheme.put(cell, colorToHex(decodedColor));
        }
        return decodedColor;
    }

    /**
     * Renders cells buttons
     */
    private void renderCellsButtons() {
        for (Map.Entry<Integer, JButton> entry : themeCellsButtons.entrySet()) {
            int cell = entry.getKey();
            JButton btn = entry.getValue();
            btn.setBackground(decodeCellColor(cell));
        }
    }

    /**
     * Main constructor
     * @param ownerFrame Owner frame (main window)
     * @param themeManager Theme manager
     */
    public ThemeConfigurationDialog(JFrame ownerFrame, ThemeManager themeManager) {
        super(ownerFrame, "Theme configuration", true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(ownerFrame);
        setResizable(false);

        currentTheme = new HashMap<>(themeManager.getCurrentTheme());

        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // Preset theme panel
        JPanel presetThemePanel = new JPanel(new GridLayout(1, 2));
        JComboBox<String> themeComboBox = new JComboBox<>(new String[]{"Classic #1", "Classic #2", "Classic #3", "Metal"});
        JButton resetThemeBtn = new JButton("Reset theme");
        resetThemeBtn.addActionListener(e -> {
            switch (themeComboBox.getSelectedIndex()) {
                case 0: currentTheme = DefaultThemes.CLASSIC_THEME_1; break;
                case 1: currentTheme = DefaultThemes.CLASSIC_THEME_2; break;
                case 2: currentTheme = DefaultThemes.CLASSIC_THEME_3; break;
                case 3: currentTheme = DefaultThemes.METAL_THEME; break;
            }
            renderCellsButtons();
        });
        presetThemePanel.add(themeComboBox);
        presetThemePanel.add(resetThemeBtn);


        // Load cell buttons
        loadCellsButtons();

        // Bottom buttons
        JButton saveBtn = new JButton("Save");
        saveBtn.setPreferredSize(new Dimension(0, 45));
        saveBtn.addActionListener(e -> {
            updateTheme = true;
            dispose();
        });
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(0, 45));
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2));

        buttonsPanel.add(saveBtn);
        buttonsPanel.add(cancelBtn);

        add(presetThemePanel, BorderLayout.NORTH);
        add(new JScrollPane(mainPanel));
        add(buttonsPanel, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setVisible(true);
    }
}
