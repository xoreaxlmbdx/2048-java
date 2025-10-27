package com.game2048.game;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.Timer;

public class GameUtils {
	private static final int COLOR_TRANSITION_SPEED = 50;
	private static final int COLOR_TIMER_INTERVAL = COLOR_TRANSITION_SPEED - (COLOR_TRANSITION_SPEED / 3);

	/**
	 * Creates smooth animation for cell colors transition
	 * @param cell Cell
	 * @param bgColor Background color
	 * @param onEnd Lambda on end
	 */
	public static void setCellStyle(JLabel cell, Color bgColor, Runnable onEnd) {
		Color previousBgColor = cell.getBackground();

		// Create transition only if colors are different
		if (!previousBgColor.equals(bgColor)) {
			int prevR = previousBgColor.getRed(), prevG = previousBgColor.getGreen(), prevB = previousBgColor.getBlue();

			// New color
			int newR = bgColor.getRed(), newG = bgColor.getGreen(), newB = bgColor.getBlue();

			// Should it increase or decrease previous color? (positive value is increase, negative is decrease)
			int incR = prevR < newR ? 1 : -1,
				incG = prevG < newG ? 1 : -1,
				incB = prevB < newB ? 1 : -1;

			// Create new timer, that increases or decreases R, G and B until all of them are new R, G, and B
			Timer colorTimer = new Timer(COLOR_TIMER_INTERVAL, new ActionListener() {
				int currentR = prevR, currentG = prevG, currentB = prevB;

				// Background color transition
				// Should it change R, G, and B?
				boolean changeR = prevR != newR, changeG = prevG != newG, changeB = prevB != newB;

				@Override
				public void actionPerformed(ActionEvent e) {
					for (int i = 0; i < COLOR_TRANSITION_SPEED; i++) {
						if (changeR) {
							currentR += incR;
						}
						if (changeG) {
							currentG += incG;
						}
						if (changeB) {
							currentB += incB;
						}

						// Now check if they are ready
						if (currentR == newR) {
							changeR = false;
						}
						if (currentG == newG) {
							changeG = false;
						}
						if (currentB == newB) {
							changeB = false;
						}
					}
					Color newColor = new Color(currentR, currentG, currentB);
					cell.setBackground(newColor);
					if (newColor.equals(bgColor)) {
						((Timer) e.getSource()).stop();
						onEnd.run();
					}
				}
			});

			colorTimer.setInitialDelay(0);
			colorTimer.start();
		} else {
			onEnd.run();
		}
	}

    /**
     * Reverses array
     * @param arr Array
     * @return Reversed array
     */
    public static int[] reverseArray(int[] arr) {
        int[] rev = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            rev[i] = arr[arr.length - 1 - i];
        }
        return rev;
    }

    /**
     * Slide and merge row
     * @param row Row
     * @return Merged row
     */
    public static int[] slideAndMergeRow(int[] row, Consumer<Integer> addScore) {
        int n = row.length;
        int totalScore = 0;

        // Compact
        int[] compact = new int[n];
        int p = 0;
        for (int v : row) if (v != 0) compact[p++] = v;

        // Merge left -> right
        int[] merged = new int[n];
        int q = 0;
        for (int i = 0; i < n; ++i) {
            if (compact[i] == 0) break;
            if (i + 1 < n && compact[i] == compact[i+1]) {
                int newValue = compact[i] * 2;
                merged[q++] = newValue;
                totalScore += newValue;
                ++i; // skip
            } else {
                merged[q++] = compact[i];
            }
        }

        // Add score
        addScore.accept(totalScore);
        return merged;
    }
}
