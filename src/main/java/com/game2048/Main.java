package com.game2048;

import com.game2048.themeManager.DefaultThemes;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
    	// Initializes themes
        DefaultThemes.initThemes();
        // Creates game manager
        SwingUtilities.invokeLater(() -> new GameManager());
    }
}