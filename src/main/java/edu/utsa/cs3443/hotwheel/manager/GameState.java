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

public class GameState {
    private String activeSaveFile;
    private Wheel wheel;
    private Challenge challenge;
    private double money;
    private double revenue;
    private int prestigePoints;
    private double timeRemaining;
    private final List<Upgrade> moneyUpgrades = new ArrayList<>();
    private final List<Upgrade> prestigeUpgrades = new ArrayList<>();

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

    public GameState(String activeSaveFile, Wheel wheel,
                     double startingMoney, double timeRemaining,
                     Challenge challenge) {

        this(activeSaveFile, wheel, startingMoney, timeRemaining);
        this.challenge = challenge;
    }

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

    public void resetRunRevenue() {
        this.revenue = 0.0;
    }

    public void addPrestigePoint(int amount) {
        prestigePoints += amount;
    }

    // Getters and Setters
    public double getMoney() { return money; }
    public void setMoney(double money) { this.money = money; }
    public int getPrestigePoints() { return prestigePoints; }
    public void setPrestigePoints(int prestigePoints) { this.prestigePoints = prestigePoints; }
    public Wheel getWheel() { return wheel; }
    public double getTimeRemaining() { return timeRemaining; }
    public void setTimeRemaining(double timeRemaining) { this.timeRemaining = timeRemaining; }
    public List<Upgrade> getMoneyUpgrades() { return Collections.unmodifiableList(moneyUpgrades);}
    public List<Upgrade> getPrestigeUpgrades() { return Collections.unmodifiableList(prestigeUpgrades);}

    public boolean spendMoney(double amount) {
        if (amount < 0 || this.money < amount) {
            return false;
        }
        this.money -= amount;
        return true;
    }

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
