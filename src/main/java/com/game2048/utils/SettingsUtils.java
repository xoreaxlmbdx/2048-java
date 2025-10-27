package com.game2048.utils;

import com.game2048.AppSettings;

import java.nio.file.Files;
import java.nio.file.Path;

public class SettingsUtils {
	/**
	 * Main settings path ("2048.json" in the root directory of game)
	 */
    static final Path MAIN_SETTINGS_PATH = Path.of("./2048.json");

    /**
     * Reads settings
     * @return Settings string
     * @throws Exception (IOException)
     */
    public static String readSettings() throws Exception {
        if (!Files.exists(MAIN_SETTINGS_PATH)) {
            Files.writeString(MAIN_SETTINGS_PATH, new AppSettings().toJson());
        }
        return Files.readString(MAIN_SETTINGS_PATH);
    }

    /**
     * Writes settings
     * @param json Settings in JSON format
     * @throws Exception (IOException)
     */
    public static void writeSettings(String json) throws Exception {
        Files.writeString(MAIN_SETTINGS_PATH, json);
    }
}
