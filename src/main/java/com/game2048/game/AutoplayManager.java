package com.game2048.game;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

import javax.swing.Timer;

public class AutoplayManager {
    //================================================================================
    // Fields
    //================================================================================

	/**
	 * Main game
	 */
	private final Game mainGame;
	/**
	 * Current timer
	 */
	private Timer currentTimer;

    private static final Random random = new Random();

    //================================================================================
    // Main methods
    //================================================================================

	/**
	 * Main constructor
	 * @param mainGame Main game map
	 */
	public AutoplayManager(Game mainGame) {
		this.mainGame = mainGame;
	}

	/**
	 * Starts autoplay
	 * @param mode Autoplay mode
	 */
	public void startAutoplay(AutoplayMode mode) {
		if (currentTimer != null) {
			stopAutoplay();
		}
		currentTimer = mode == AutoplayMode.Random ? randomAutoplay() : circleAutoplay();
		currentTimer.setInitialDelay(0);
		currentTimer.start();
	}

	/**
	 * Stops autoplay
	 */
	public void stopAutoplay() {
		if (currentTimer != null) {
			currentTimer.stop();
			currentTimer = null;
		}
	}

	/**
	 * Random autoplay mode
	 * @return Timer
	 */
	private Timer randomAutoplay() {
		return new Timer(10, e -> {
			if (mainGame.isGameOver()) {
				stopAutoplay();
			} else if (mainGame.isGameRunning()) {
				MoveEvent randomMove = MoveEvent.values()[random.nextInt(MoveEvent.values().length)];
				mainGame.passEvent(randomMove);
			}
		});
	}

	/**
	 * Circle autoplay (left - up - right - down)
	 * @return Timer
	 */
	private Timer circleAutoplay() {
		return new Timer(10, new ActionListener() {
			static final MoveEvent[] EVENTS = new MoveEvent[] {MoveEvent.Up, MoveEvent.Down, MoveEvent.Left, MoveEvent.Right};
			int eventIndex = 0;
			@Override
			public void actionPerformed(ActionEvent e) {
				if (mainGame.isGameOver()) {
					stopAutoplay();
				} else if (mainGame.isGameRunning()) {
					mainGame.passEvent(EVENTS[eventIndex]);
					eventIndex++;
					if (eventIndex == EVENTS.length) {
						eventIndex = 0;
					}
				}
			}
		});
	}
}
