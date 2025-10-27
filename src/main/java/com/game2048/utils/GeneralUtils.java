package com.game2048.utils;

import javax.swing.*;

public class GeneralUtils {
	/**
	 * Shows exception message
	 * @param msg Exception explanation
	 * @param e Exception
	 */
    public static void showExceptionMessage(String msg, Exception e) {
        JOptionPane.showMessageDialog(null, msg + ":\n" + e.toString(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
