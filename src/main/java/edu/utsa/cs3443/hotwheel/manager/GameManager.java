package edu.utsa.cs3443.hotwheel.manager;

import edu.utsa.cs3443.hotwheel.model.Wheel;
import edu.utsa.cs3443.hotwheel.model.WheelSegment;

/**
 * Manages the rules of a run. It starts the run, resolves spins, counts down
 * the timer and upgrades segments.
 */
public class GameManager {
    /** Default run length in seconds. */
    private static final double DEFAULT_RUN_SECONDS = 300.0;

    /** Current game state. */
    private GameState gameState;
    /** True while the run is active. */
    private boolean isRunning;

    /**
     * Creates a manager that is not yet running.
     *
     * @param gameState state to manage
     */
    public GameManager(GameState gameState) {
        this.gameState = gameState;
        this.isRunning = false;
    }

    /**
     * Starts the run. If the previous run ran out of time, its run data is reset
     * first.
     */
    public void startRun() {
        if (gameState == null) {
            this.isRunning = false;
            return;
        }

        if (gameState.getTimeRemaining() <= 0) {
            gameState.resetRunData(DEFAULT_RUN_SECONDS);
        }

        this.isRunning = gameState.getTimeRemaining() > 0;
    }


    /**
     * Finds the segment landed on and adds its payout, including the wheel's bonus
     * and multiplier. Does nothing if the run is over.
     *
     * @param finalRotation final wheel angle in degrees
     * @return landed segment, or null
     */
    public WheelSegment spinWheel(double finalRotation) {
        if (!isRunning) return null;

        Wheel wheel = gameState.getWheel();

        WheelSegment landedSegment =
                wheel.getLandedSegment(finalRotation);

        if (landedSegment != null) {
            double earned = (landedSegment.getValue() + wheel.getMoneyAdditive()) * wheel.getMoneyMultiplier();

            gameState.addMoney(earned);
        }

        return landedSegment;
    }


    /**
     * Enlarges a wheel segment, making it more likely to be landed on. Only works
     * while the run is active.
     *
     * @param segment segment to enlarge
     * @param amount size to add
     */
    public void upgradeSegmentSize(WheelSegment segment, double amount) {
        if (!isRunning) return;

        gameState.getWheel().increaseSegmentSize(segment, amount);
    }



    /**
     * Subtracts the elapsed time from the run. The run ends when the time reaches
     * zero.
     *
     * @param deltaSeconds seconds elapsed
     */
    public void updateTimer(double deltaSeconds) {
        if (!isRunning || gameState == null) return;
        double remaining = gameState.getTimeRemaining() - deltaSeconds;
        gameState.setTimeRemaining(Math.max(0.0, remaining));
        if (gameState.getTimeRemaining() <= 0) {
            this.isRunning = false; // Run ends when time runs out
        }
    }

    /**
     * Gets the game state.
     *
     * @return game state
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Sets the game state.
     *
     * @param gameState new game state
     */
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    /**
     * Checks if the run is active.
     *
     * @return true if running
     */
    public boolean isRunning() {
        return isRunning;
    }
}