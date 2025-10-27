package com.game2048.ui;

import com.game2048.themeManager.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/**
 * Game editor dialog, that allows the user to edit the game (the map and the score)
 */
public class GameEditorDialog extends JDialog {
    //================================================================================
    // Fields
    //================================================================================

	/**
	 * Raw map
	 * It contains array like { { 0, 1, 2, 3 }, {0, 1, 2, 3} }, where numbers are power of two (except 0 - it represents empty cell)
	 */
    public ArrayList<ArrayList<Integer>> rawMap = new ArrayList<>();
    /**
     * Score
     */
    public int score;
    /**
     * Map width and map height
     */
    public int mapWidth, mapHeight;
    /**
     * Theme manager
     */
    private final ThemeManager themeManager;
    /**
     * Apply changes to game (true) or not (false)
     */
    public boolean updateGame = false;
    /**
     * Main panel and map cells grid panel
     */
    private final JPanel mainPanel, mapCellsGridPanel;
    /**
     * Map editor border
     */
    private JPanel mapEditorBorder = null;

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Creates cool input panel
     * @param comp Component that should be in panel
     * @param mainPanel Main panel
     * @param title Panel title
     * @param panelWidth New panel width
     * @param panelHeight New panel height
     * @return Input panel
     */
    private static JPanel createInputPanel(Component comp, JPanel mainPanel, String title, int panelWidth, int panelHeight) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(comp, BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setPreferredSize(new Dimension(panelWidth, panelHeight));
        panel.setMaximumSize(new Dimension(panelWidth, panelHeight));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(panel);
        return panel;
    }

    /**
     * Generates main map from rawMainMap (because it contains powers of two)
     * @return Normal main map
     */
    public int[][] generateMainMap() throws Exception {
        int[][] map = new int[mapHeight][mapWidth];
        if (rawMap.size() == mapHeight) {
            for (int i = 0; i < rawMap.size(); i++) {
                ArrayList<Integer> row = rawMap.get(i);
                if (row.size() == mapWidth) {
                    for (int j = 0; j < row.size(); j++) {
                        int pow = row.get(j);
                        // Calculating normal cell value
                        int number = (int)Math.round(pow == 0 ? 0 : Math.pow(2, pow));
                        map[i][j] = number;
                    }
                } else {
                    throw new Exception("row size isn't equals to mainWidth");
                }
            }
        } else {
            throw new Exception("rawMainMap size isn't equals to mainHeight");
        }
        return map;
    }

    /**
     * Updates spinner cell style
     * @param spinner Spinner
     * @param model Cell spinner model
     */
    private void updateSpinnerCellStyle(JSpinner spinner, CellSpinnerModel model) {
        int cellValue = model.currentCellValue;
        if (cellValue >= 0) {
            int num = (int)Math.round(cellValue == 0 ? 0 : Math.pow(2, cellValue));
            HashMap<Integer, String> theme = themeManager.getCurrentTheme();
            Color decodedColor;
            try {
                decodedColor = Color.decode(theme.getOrDefault(num, "#FFFFFF"));
            } catch (Exception e) {
                decodedColor = Color.WHITE;
            }
            JTextField textField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
            spinner.setBackground(decodedColor);
            textField.setBackground(decodedColor);
            textField.setForeground(ThemeManager.getTextColor(decodedColor));
        }
    }

    /**
     * Renders cells
     */
    private void renderCells() {
        mapCellsGridPanel.setLayout(new GridLayout(mapHeight, mapWidth));
        mapCellsGridPanel.removeAll();
        for (int i = 0; i < rawMap.size(); i++) {
            ArrayList<Integer> row = rawMap.get(i);
            // Each element in the row is a power of two
            for (int j = 0; j < row.size(); j++) {
                int pow = row.get(j);
                // Calculating normal cell value
                int number = (int)Math.round(pow == 0 ? 0 : Math.pow(2, pow));
                // Creating spinner model
                CellSpinnerModel spinnerModel = new CellSpinnerModel();
                // Creating cell
                JSpinner cellSpinner = new JSpinner(spinnerModel);
                cellSpinner.setEditor(new JSpinner.NumberEditor(cellSpinner, "#"));
                ((JSpinner.DefaultEditor) cellSpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);
                cellSpinner.setFont(new Font("SansSerif", Font.BOLD, 50));
                cellSpinner.setOpaque(true);
                spinnerModel.setValue(number);
                int rowIndex = i, cellIndex = j;
                cellSpinner.addChangeListener(e -> {
                    updateSpinnerCellStyle(cellSpinner, spinnerModel);
                    int cellValue = spinnerModel.currentCellValue;
                    if (cellValue >= 0) {
                    	rawMap.get(rowIndex).set(cellIndex, cellValue);
                    }
                });
                updateSpinnerCellStyle(cellSpinner, spinnerModel);
                mapCellsGridPanel.add(cellSpinner);
            }
        }
        mapCellsGridPanel.repaint();
        mapCellsGridPanel.revalidate();
    }


    /**
     * Updates mapEditorBorder's title (map size)
     */
    private void updateMapEditorBorder() {
        if (mapEditorBorder != null) {
            mapEditorBorder.setBorder(BorderFactory.createTitledBorder(String.format("<html><h1>%sx%s</h1></html>", mapHeight, mapWidth)));
        }
    }

    /**
     * Decreases map width
     */
    private void decreaseMapWidth() {
        if (mapWidth != 1) {
            for (ArrayList<Integer> row : rawMap) {
                row.removeLast();
                mapWidth = row.size();
            }
            updateMapEditorBorder();
            renderCells();
        }
    }

    /**
     * Decreases map height
     */
    private void decreaseMapHeight() {
        if (mapHeight != 1) {
            rawMap.removeLast();
            mapHeight = rawMap.size();
            updateMapEditorBorder();
            renderCells();
        }
    }

    /**
     * Increases map width
     */
    private void increaseMapWidth() {
        for (ArrayList<Integer> row : rawMap) {
            row.add(0);
            mapWidth = row.size();
        }
        updateMapEditorBorder();
        renderCells();
    }

    /**
     * Increases map height
     */
    private void increaseMapHeight() {
    	rawMap.add(new ArrayList<>(Collections.nCopies(mapWidth, 0)));
        mapHeight = rawMap.size();
        updateMapEditorBorder();
        renderCells();
    }

    /**
     * Creates colorful button
     * @param text Button text
     * @param tooltip Button tooltip
     * @param btnColor Button color
     * @return Button
     */
    private JButton createColorfulButton(String text, String tooltip, Color btnColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(btnColor.darker().darker());
                } else if (getModel().isRollover()) {
                    g.setColor(btnColor.darker());
                } else {
                    g.setColor(btnColor);
                }
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 50));
        button.setFocusable(false);
        button.setToolTipText(tooltip);
        button.setContentAreaFilled(false);
        return button;
    }

    /**
     * Creates map editor controls
     * @param rightControls Right controls (plus/minus for columns)
     * @param bottomControls Bottom controls (plus/minus for rows)
     */
    private void createMapEditorControls(JPanel rightControls, JPanel bottomControls) {
        /* Right controls */
        // Increase button
        JButton increaseWidthBtn = createColorfulButton("+", "Increase width", Color.green);
        rightControls.add(increaseWidthBtn);
        // Decrease button
        JButton decreaseWidthBtn = createColorfulButton("-", "Decrease width", Color.red);
        rightControls.add(decreaseWidthBtn);

        increaseWidthBtn.addActionListener(e -> increaseMapWidth());
        decreaseWidthBtn.addActionListener(e -> decreaseMapWidth());

        /* Bottom controls */
        // Increase button
        JButton increaseHeightBtn = createColorfulButton("+", "Increase height", Color.green);
        bottomControls.add(increaseHeightBtn);
        // Decrease button
        JButton decreaseHeightBtn = createColorfulButton("-", "Decrease height", Color.red);
        bottomControls.add(decreaseHeightBtn);

        increaseHeightBtn.addActionListener(e -> increaseMapHeight());
        decreaseHeightBtn.addActionListener(e -> decreaseMapHeight());
    }

    /**
     * Creates map editor
     */
    private void createMapEditor() {
        JPanel mapEditorPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Map cells grid panel
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 100;
        gbc.weighty = 85;
        mapEditorPanel.add(new JScrollPane(mapCellsGridPanel), gbc);

        mapCellsGridPanel.setBackground(Color.black);

        // Right controls
        JPanel rightControls = new JPanel(new GridLayout(2, 1));
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 3;
        mapEditorPanel.add(rightControls, gbc);

        // Bottom controls
        JPanel bottomControls = new JPanel(new GridLayout(1, 2));
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 3;
        mapEditorPanel.add(bottomControls, gbc);

        createMapEditorControls(rightControls, bottomControls);

        mapEditorBorder = createInputPanel(mapEditorPanel, mainPanel, "Map editor", getWidth(), 10000);

        updateMapEditorBorder();
        renderCells();
    }

    /**
     * Main constructor
     * @param mapWidth Map width
     * @param mapHeight Map height
     * @param map Map
     * @param score Score
     * @param ownerFrame Owner frame
     * @param themeManager Theme manager
     */
    public GameEditorDialog(int mapWidth, int mapHeight, int[][] map, int score, JFrame ownerFrame, ThemeManager themeManager) throws Exception {
        super(ownerFrame, "Game editor", true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 750);
        setLocationRelativeTo(ownerFrame);
        setResizable(false);

        this.score = score;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.themeManager = themeManager;

        int rowLength = -1;

        // Convert map to rawMainMap
        for (int[] row : map) {
            if (rowLength == -1) {
                rowLength = row.length;
            }
            if (row.length == rowLength) {
                ArrayList<Integer> rawRow = new ArrayList<>();
                for (int num : row) {
                    if (num == 0) {
                        rawRow.add(0);
                    } else if ((num > 0) && ((num & (num - 1)) == 0)) {
                        int pow = (int) (Math.log(num) / Math.log(2));
                        if (pow == 0) {
                            throw new Exception("Invalid pow");
                        } else {
                            rawRow.add(pow);
                        }
                    } else {
                        throw new Exception("Invalid number: " + num);
                    }
                }
                rawMap.add(rawRow);
            } else {
                throw new Exception("Invalid row length");
            }
        }

        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        mapCellsGridPanel = new JPanel();

        // Score spinner
        int scoreSpinnerHeight = 125;

        JSpinner scoreSpinner = new JSpinner(new SpinnerNumberModel(score, 0, Integer.MAX_VALUE, 1));
        scoreSpinner.setEditor(new JSpinner.NumberEditor(scoreSpinner, "#"));
        ((JSpinner.DefaultEditor) scoreSpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);
        scoreSpinner.setFont(new Font("SansSerif", Font.BOLD, 50));
        scoreSpinner.addChangeListener(e -> this.score = (int)scoreSpinner.getValue());
        createInputPanel(scoreSpinner, mainPanel, "<html><h2>Score</h2></html>", getWidth(), scoreSpinnerHeight);

        createMapEditor();

        // Bottom buttons
        JButton saveBtn = new JButton("Save");
        saveBtn.setPreferredSize(new Dimension(0, 45));
        saveBtn.addActionListener(e -> {
            updateGame = true;
            dispose();
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setPreferredSize(new Dimension(0, 45));
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2));

        buttonsPanel.add(saveBtn);
        buttonsPanel.add(cancelBtn);

        add(mainPanel);
        add(buttonsPanel, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setVisible(true);
    }
}
