package com.game2048.themeManager;

import java.util.HashMap;

/**
 * Colors of different cells
 */
public class DefaultThemes {
    //================================================================================
    // Fields
    //================================================================================

    /**
     * Classic theme #1
     */
    public static final HashMap<Integer, String> CLASSIC_THEME_1 = new HashMap<>();
    /**
     * Classic theme #2
     */
    public static final HashMap<Integer, String> CLASSIC_THEME_2 = new HashMap<>();
    /**
     * Classic theme #3
     */
    public static final HashMap<Integer, String> CLASSIC_THEME_3 = new HashMap<>();
    /**
     * Metal theme (blue)
     */
    public static final HashMap<Integer, String> METAL_THEME = new HashMap<>();

    //================================================================================
    // Main methods
    //================================================================================

    /**
     * Initializes themes
     */
    public static void initThemes() {
        // Classic theme #1
        CLASSIC_THEME_1.put(2, "#7CB5E2");
        CLASSIC_THEME_1.put(4, "#4495D4");
        CLASSIC_THEME_1.put(8, "#2F6895");
        CLASSIC_THEME_1.put(16, "#F5BD70");
        CLASSIC_THEME_1.put(32, "#F2A032");
        CLASSIC_THEME_1.put(64, "#CD8829");
        CLASSIC_THEME_1.put(128, "#E37051");
        CLASSIC_THEME_1.put(256, "#DE5833");
        CLASSIC_THEME_1.put(512, "#BD4A2B");
        CLASSIC_THEME_1.put(1024, "#5454DA");
        CLASSIC_THEME_1.put(2048, "#3B3C99");

        // Classic theme #2
        CLASSIC_THEME_2.put(2, "#d9ffaa");
        CLASSIC_THEME_2.put(4, "#89fbff");
        CLASSIC_THEME_2.put(8, "#ffdfff");
        CLASSIC_THEME_2.put(16, "#bd07ff");
        CLASSIC_THEME_2.put(32, "#8349ff");
        CLASSIC_THEME_2.put(64, "#379944");
        CLASSIC_THEME_2.put(128, "#5fa2f0");
        CLASSIC_THEME_2.put(256, "#62f9ba");
        CLASSIC_THEME_2.put(512, "#ac433a");
        CLASSIC_THEME_2.put(1024, "#fec601");
        CLASSIC_THEME_2.put(2048, "#ee5622");

        // Classic theme #3
        CLASSIC_THEME_3.put(2, "#eee4da");
        CLASSIC_THEME_3.put(4, "#eee1c9");
        CLASSIC_THEME_3.put(8, "#f3b27a");
        CLASSIC_THEME_3.put(16, "#f69664");
        CLASSIC_THEME_3.put(32, "#f77c5f");
        CLASSIC_THEME_3.put(64, "#f75f3b");
        CLASSIC_THEME_3.put(128, "#edd073");
        CLASSIC_THEME_3.put(256, "#edcc62");
        CLASSIC_THEME_3.put(512, "#edc950");
        CLASSIC_THEME_3.put(1024, "#edc53f");
        CLASSIC_THEME_3.put(2048, "#edc22e");

        // Metal
        METAL_THEME.put(2, "#E0E0FF");
        METAL_THEME.put(4, "#CCCCFF");
        METAL_THEME.put(8, "#B3B3FF");
        METAL_THEME.put(16, "#9999FF");
        METAL_THEME.put(32, "#8080FF");
        METAL_THEME.put(64, "#6B6BFF");
        METAL_THEME.put(128, "#5555FF");
        METAL_THEME.put(256, "#4040FF");
        METAL_THEME.put(512, "#2A2AFF");
        METAL_THEME.put(1024, "#1515FF");
        METAL_THEME.put(2048, "#0000FF");
    }
}
