package edu.utsa.cs3443.hotwheel.model;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * An upgrade the player can buy to improve the wheel. It tracks its level,
 * cost and effect.
 */
public class Upgrade {
    /** Display name. */
    private String name;
    /** Display description. */
    private String description;
    /** Current level. */
    private int level;
    /** Money cost. */
    private double costMoney;
    /** Prestige point cost. */
    private int costPrestige;
    /** True if kept between runs. */
    private boolean permanent;
    /** Effect type. */
    private UpgradeType type;
    /** Times each segment was upgraded. */
    private final Map<String, Integer> segmentUpgradeCounts = new HashMap<>();

    /**
     * Creates a level 1 upgrade.
     *
     * @param name display name
     * @param description display description
     * @param costMoney money cost
     * @param costPrestige prestige cost
     * @param permanent true if kept between runs
     * @param type effect type
     */
    public Upgrade(String name, String description, double costMoney, int costPrestige, boolean permanent, UpgradeType type) {
        this.name = name;
        this.description = description;
        this.level = 1;
        this.costMoney = costMoney;
        this.costPrestige = costPrestige;
        this.permanent = permanent;
        this.type = type;
    }

    /**
     * Applies one purchase of this upgrade to the wheel. Size upgrades also record
     * which segment was chosen.
     *
     * @param wheel target wheel
     * @param selectedSegment target segment, only for size upgrades
     */
    public void applyUpgrade(Wheel wheel, WheelSegment selectedSegment) {

        if (type == UpgradeType.SEGMENT_SIZE) {

            if (selectedSegment == null ||
                    !wheel.getSegments().contains(selectedSegment)) {
                return;
            }

            String label = selectedSegment.getLabel();

            segmentUpgradeCounts.put(
                    label,
                    segmentUpgradeCounts.getOrDefault(label, 0) + 1
            );
        }

        applyEffect(wheel, selectedSegment, level);
    }

    /**
     * Changes the wheel based on the upgrade type: spin time, multiplier, segment
     * size or flat bonus.
     *
     * @param wheel target wheel
     * @param selectedSegment target segment
     * @param upgradeLevel level being applied
     */
    private void applyEffect(Wheel wheel, WheelSegment selectedSegment,
                             int upgradeLevel) {

        switch (type) {
            case SPIN_DURATION:
                wheel.reduceSpinDuration(0.2 * upgradeLevel);
                break;

            case MONEY_MULTIPLIER:
                wheel.increaseMoneyMultiplier(1.1);
                break;

            case SEGMENT_SIZE:
                wheel.increaseSegmentSize(selectedSegment, 10.0);
                break;

            case PAYOUT_BOOST:
                wheel.increasePayouts(10.0);
                break;
        }
    }

    /**
     * Restores this upgrade's effects after the wheel is reset, so permanent
     * upgrades carry into new runs.
     *
     * @param wheel target wheel
     */
    public void reapplyEffects(Wheel wheel) {

        if (type == UpgradeType.SEGMENT_SIZE) {

            for (WheelSegment segment : wheel.getSegments()) {

                int count = segmentUpgradeCounts.getOrDefault(
                        segment.getLabel(), 0
                );

                wheel.increaseSegmentSize(segment, count * 10.0);
            }

        } else {

            for (int i = 1; i < level; i++) {
                applyEffect(wheel, null, i);
            }
        }
    }


    /** Raises the level by one and makes the money cost 1.5 times higher. */
    public void increaseLevel() {
        this.level++;
        this.costMoney *= 1.5; // Scale cost with level
    }

    // Getters
    /**
     * Gets the name.
     *
     * @return name
     */
    public String getName() { return name; }
    /**
     * Gets the description.
     *
     * @return description
     */
    public String getDescription() { return description; }
    /**
     * Gets the level.
     *
     * @return level
     */
    public int getLevel() { return level; }
    /**
     * Gets the money cost.
     *
     * @return money cost
     */
    public double getCostMoney() { return costMoney; }
    /**
     * Gets the prestige cost.
     *
     * @return prestige cost
     */
    public int getCostPrestige() { return costPrestige; }
    /**
     * Checks if permanent.
     *
     * @return true if permanent
     */
    public boolean isPermanent() { return permanent; }
    /**
     * Gets the type.
     *
     * @return type
     */
    public UpgradeType getType() { return type; }
    /**
     * Gets upgrade counts per segment.
     *
     * @return read-only map
     */
    public Map<String, Integer> getSegmentUpgradeCounts() {return Collections.unmodifiableMap(segmentUpgradeCounts);}
}
