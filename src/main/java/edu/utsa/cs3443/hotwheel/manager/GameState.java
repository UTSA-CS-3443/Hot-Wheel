package edu.utsa.cs3443.hotwheel.manager;

import edu.utsa.cs3443.hotwheel.model.Challenge;
import edu.utsa.cs3443.hotwheel.model.Wheel;
import edu.utsa.cs3443.hotwheel.model.Upgrade;
import edu.utsa.cs3443.hotwheel.model.UpgradeType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import edu.utsa.cs3443.hotwheel.model.WheelSegment;

/**
 * Stores the player's progress: money, prestige points, time left, the wheel
 * and all upgrades.
 */
public class GameState {
    /** Active save name. */
    private String activeSaveFile;
    /** The game wheel. */
    private Wheel wheel;
    /** Money challenge, may be null. */
    private Challenge challenge;
    /** Current money. */
    private double money;
    /**
     * Earnings counted toward the next challenge. Spending money does not lower
     * it.
     */
    private double revenue;
    /** Current prestige points. */
    private int prestigePoints;
    /** Seconds left in the run. */
    private double timeRemaining;
    /** Money upgrades. */
    private final List<Upgrade> moneyUpgrades = new ArrayList<>();
    /** Permanent upgrades. */
    private final List<Upgrade> prestigeUpgrades = new ArrayList<>();

    /**
     * Creates a state without a challenge.
     *
     * @param activeSaveFile save name
     * @param wheel game wheel
     * @param startingMoney starting money
     * @param timeRemaining seconds left
     */
    public GameState(String activeSaveFile, Wheel wheel,
                     double startingMoney, double timeRemaining) {

        this.activeSaveFile = activeSaveFile;
        this.wheel = wheel;
        this.money = startingMoney;
        this.prestigePoints = 0;
        this.timeRemaining = timeRemaining;

        loadDefaultUpgrades();
        loadPrestigeUpgrades();
    }

    /**
     * Creates a state with a challenge.
     *
     * @param activeSaveFile save name
     * @param wheel game wheel
     * @param startingMoney starting money
     * @param timeRemaining seconds left
     * @param challenge money challenge
     */
    public GameState(String activeSaveFile, Wheel wheel,
                     double startingMoney, double timeRemaining,
                     Challenge challenge) {

        this(activeSaveFile, wheel, startingMoney, timeRemaining);
        this.challenge = challenge;
    }

    /**
     * Changes the player's money. Earnings also count toward the challenge, and
     * each completed challenge awards a prestige point.
     *
     * @param amount amount to add (negative to subtract)
     */
    public void addMoney(double amount) {
        this.money += amount;
        if(amount >= 0) {
            revenue += amount;
        }
        if (amount >= 0 && challenge != null) {
            int wins = challenge.checkCompletion(revenue);
            if (wins > 0) {
                addPrestigePoint(wins);
                revenue = challenge.getRemainingMoney();
            }
        }
    }

    /** Resets challenge revenue to zero. */
    public void resetRunRevenue() {
        this.revenue = 0.0;
    }

    /**
     * Adds prestige points.
     *
     * @param amount points to add
     */
    public void addPrestigePoint(int amount) {
        prestigePoints += amount;
    }

    // Getters and Setters
    /**
     * Gets money.
     *
     * @return money
     */
    public double getMoney() { return money; }
    /**
     * Sets money.
     *
     * @param money new amount
     */
    public void setMoney(double money) { this.money = money; }
    /**
     * Gets prestige points.
     *
     * @return prestige points
     */
    public int getPrestigePoints() { return prestigePoints; }
    /**
     * Sets prestige points.
     *
     * @param prestigePoints new total
     */
    public void setPrestigePoints(int prestigePoints) { this.prestigePoints = prestigePoints; }
    /**
     * Gets the wheel.
     *
     * @return wheel
     */
    public Wheel getWheel() { return wheel; }
    /**
     * Gets time left.
     *
     * @return seconds left
     */
    public double getTimeRemaining() { return timeRemaining; }
    /**
     * Sets time left.
     *
     * @param timeRemaining seconds left
     */
    public void setTimeRemaining(double timeRemaining) { this.timeRemaining = timeRemaining; }
    /**
     * Gets money upgrades.
     *
     * @return read-only list
     */
    public List<Upgrade> getMoneyUpgrades() { return Collections.unmodifiableList(moneyUpgrades);}
    /**
     * Gets prestige upgrades.
     *
     * @return read-only list
     */
    public List<Upgrade> getPrestigeUpgrades() { return Collections.unmodifiableList(prestigeUpgrades);}

    /**
     * Subtracts money only if the amount is not negative and the player can afford
     * it.
     *
     * @param amount amount to spend
     * @return true if successful
     */
    public boolean spendMoney(double amount) {
        if (amount < 0 || this.money < amount) {
            return false;
        }
        this.money -= amount;
        return true;
    }

    /**
     * Resets the money upgrades to their level 1 versions, which are bought with
     * money.
     */
    private void loadDefaultUpgrades() {
        moneyUpgrades.clear();
        moneyUpgrades.add(new Upgrade(
                "Additive Money Bonus",
                "Adds flat bonus money to spin payouts.",
                60.0,
                0,
                false,
                UpgradeType.PAYOUT_BOOST
        ));
        moneyUpgrades.add(new Upgrade(
                "Multiplicative Money Bonus",
                "Multiplies money earned from spins.",
                75.0,
                0,
                false,
                UpgradeType.MONEY_MULTIPLIER
        ));
        moneyUpgrades.add(new Upgrade(
                "Wheel Segment Size",
                "Increases the size of your chosen wheel segment.",
                100.0,
                0,
                false,
                UpgradeType.SEGMENT_SIZE
        ));
        moneyUpgrades.add(new Upgrade(
                "Wheel Cooldown Decrease",
                "Reduces wheel spin / cooldown duration.",
                50.0,
                0,
                false,
                UpgradeType.SPIN_DURATION
        ));
    }

    /** Creates the permanent upgrades, which are bought with prestige points. */
    private void loadPrestigeUpgrades() {
        prestigeUpgrades.clear();
        prestigeUpgrades.add(new Upgrade(
                "Permanent Additive Money Bonus",
                "PERMANENTLY adds flat bonus money to spin payouts",
                0.0,
                1,
                true,
                UpgradeType.PAYOUT_BOOST
        ));
        prestigeUpgrades.add(new Upgrade(
                "Permanent Multiplicative Money Bonus",
                "PERMANENTLY multiplies money earned from spins",
                0.0,
                2,
                true,
                UpgradeType.MONEY_MULTIPLIER
        ));
        prestigeUpgrades.add(new Upgrade(
                "Permanent Wheel Segment Size",
                "PERMANENTLY increases the size of your chosen wheel segment",
                0.0,
                3,
                true,
                UpgradeType.SEGMENT_SIZE
        ));
        prestigeUpgrades.add(new Upgrade(
                "Permanent Wheel Cooldown Decrease",
                "PERMANENTLY reduces wheel spin / cooldown duration",
                0.0,
                4,
                true,
                UpgradeType.SPIN_DURATION
        ));


    }

    /**
     * Resets money, time, money upgrades and the wheel for a new run. Prestige
     * upgrades are kept and reapplied.
     *
     * @param runDuration new run length in seconds
     */
    public void resetRunData(double runDuration) {

        this.money = 0.0;
        this.revenue = 0.0;
        this.timeRemaining = runDuration;

        loadDefaultUpgrades();

        wheel.resetToBase();

        for (Upgrade upgrade : prestigeUpgrades) {
            upgrade.reapplyEffects(wheel);
        }
    }

    /**
     * Reapplies upgrades from a save file until each one reaches its saved level.
     *
     * @param permanent true for prestige upgrades
     * @param savedLevels saved level per type
     * @param savedSegmentCounts saved count per segment
     */
    public void restoreSavedUpgrades(
            boolean permanent,
            Map<UpgradeType, Integer> savedLevels,
            Map<String, Integer> savedSegmentCounts) {

        List<Upgrade> upgrades = permanent
                ? prestigeUpgrades
                : moneyUpgrades;

        for (Upgrade upgrade : upgrades) {

            int targetLevel =
                    savedLevels.getOrDefault(upgrade.getType(), 1);

            if (upgrade.getType() == UpgradeType.SEGMENT_SIZE) {

                restoreSegmentUpgrade(
                        upgrade,
                        targetLevel,
                        savedSegmentCounts
                );

            } else {

                while (upgrade.getLevel() < targetLevel) {
                    upgrade.applyUpgrade(wheel, null);
                    upgrade.increaseLevel();
                }
            }
        }
    }
    //Helper function
    /**
     * Reapplies size upgrades to the segments they were bought for. Older saves
     * without segment counts apply them to Platinum.
     *
     * @param upgrade segment upgrade
     * @param targetLevel saved level
     * @param savedSegmentCounts saved count per segment
     */
    private void restoreSegmentUpgrade(
            Upgrade upgrade,
            int targetLevel,
            Map<String, Integer> savedSegmentCounts) {

        for (WheelSegment segment : wheel.getSegments()) {

            int count = savedSegmentCounts.getOrDefault(
                    segment.getLabel(), 0
            );

            // Compatibility with older save files
            if (savedSegmentCounts.isEmpty()
                    && segment.getLabel().equals("Platinum")) {

                count = Math.max(0, targetLevel - 1);
            }

            for (int i = 0; i < count; i++) {
                upgrade.applyUpgrade(wheel, segment);
                upgrade.increaseLevel();
            }
        }
    }
}
