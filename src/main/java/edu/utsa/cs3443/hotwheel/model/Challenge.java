package edu.utsa.cs3443.hotwheel.model;

import edu.utsa.cs3443.hotwheel.manager.GameState;

/**
 * A repeating money goal. Each time it is completed, the level goes up and the
 * next target gets higher.
 */
public class Challenge {
    /** Money needed to win. */
    private double targetMoney;
    /** Base target. */
    private double defaultValue;
    /** Controls target growth. */
    private double challengeMultiplier;
    /** Current level. */
    private double challengeLevel;
    /** Money left after the last check. */
    private double remainingMoney;

    /**
     * Creates a challenge.
     *
     * @param defaultValue base target
     * @param challengeMultiplier growth factor
     * @param challengeLevel starting level
     */
    public Challenge(double defaultValue, double challengeMultiplier, double challengeLevel) {
        this.defaultValue = defaultValue;
        this.challengeMultiplier = challengeMultiplier;
        this.challengeLevel = challengeLevel;
        updateTargetMoney();
    }

    /** Calculates the target for the current level and rounds it to the nearest 50. */
    public void updateTargetMoney() {
        targetMoney = Math.round((defaultValue + challengeMultiplier * Math.pow(challengeLevel - 1, 1.2)) / 50.0) * 50.0;    
    }
    /**
     * Checks how many challenges the amount completes, leveling up after each one.
     * Any leftover money is stored.
     *
     * @param amount money to check
     * @return number completed
     */
    public int checkCompletion(double amount) {
        int wins = 0;
            while(amount >= targetMoney)
            {
                amount -= targetMoney;
                challengeLevel++;
                updateTargetMoney();
                wins++;
            }
        remainingMoney = amount;
        return wins;
    }

    // Getters and Setters
    /**
     * Gets the target.
     *
     * @return target money
     */
    public double getTargetMoney() { return targetMoney; }
    /**
     * Gets the base target.
     *
     * @return base target
     */
    public double getDefaultValue() { return defaultValue; }
    /**
     * Gets the growth factor.
     *
     * @return growth factor
     */
    public double getChallengeMultiplier() { return challengeMultiplier; }
    /**
     * Gets the level.
     *
     * @return level
     */
    public double getChallengeLevel() { return challengeLevel; }
    /**
     * Gets leftover money.
     *
     * @return leftover money
     */
    public double getRemainingMoney() { return remainingMoney; }
}
