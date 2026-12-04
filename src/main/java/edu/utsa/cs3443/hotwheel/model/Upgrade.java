package edu.utsa.cs3443.hotwheel.model;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

public class Upgrade {
    private String name;
    private String description;
    private int level;
    private double costMoney;
    private int costPrestige;
    private boolean permanent;
    private UpgradeType type;
    private final Map<String, Integer> segmentUpgradeCounts = new HashMap<>();

    public Upgrade(String name, String description, double costMoney, int costPrestige, boolean permanent, UpgradeType type) {
        this.name = name;
        this.description = description;
        this.level = 1;
        this.costMoney = costMoney;
        this.costPrestige = costPrestige;
        this.permanent = permanent;
        this.type = type;
    }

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
                wheel.increasePayouts(10.0 * upgradeLevel);
                break;
        }
    }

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


    public void increaseLevel() {
        this.level++;
        this.costMoney *= 1.5; // Scale cost with level
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getLevel() { return level; }
    public double getCostMoney() { return costMoney; }
    public int getCostPrestige() { return costPrestige; }
    public boolean isPermanent() { return permanent; }
    public UpgradeType getType() { return type; }
    public Map<String, Integer> getSegmentUpgradeCounts() {return Collections.unmodifiableMap(segmentUpgradeCounts);}
}