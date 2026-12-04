package edu.utsa.cs3443.hotwheel.model;

import java.util.List;
import java.util.Random;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.scene.Node;
import javafx.util.Duration;
import java.util.Map;
import java.util.HashMap;

/**
 * The spinning wheel. It holds the segments and payout stats, and remembers
 * their starting values so they can be reset.
 */
public class Wheel {
    /** Wheel segments. */
    private List<WheelSegment> segments;
    /** Spin length in seconds. */
    private double spinDuration;
    /** Payout multiplier. */
    private double moneyMultiplier;
    /** Flat payout bonus. */
    private double moneyAdditive;
    /** Starting spin length. */
    private final double baseSpinDuration;
    /** Starting multiplier. */
    private final double baseMoneyMultiplier;
    /** Starting bonus. */
    private final double baseMoneyAdditive;

    /** Starting segment sizes. */
    private final Map<WheelSegment, Double> baseSegmentSizes = new HashMap<>();

    /**
     * Creates a wheel and records its base values.
     *
     * @param segments wheel segments
     * @param spinDuration spin length in seconds
     * @param moneyMultiplier payout multiplier
     * @param moneyAdditive flat bonus
     */
    public Wheel(List<WheelSegment> segments,
                 double spinDuration,
                 double moneyMultiplier,
                 double moneyAdditive) {

        this.segments = segments;
        this.spinDuration = spinDuration;
        this.moneyMultiplier = moneyMultiplier;
        this.moneyAdditive = moneyAdditive;

        this.baseSpinDuration = spinDuration;
        this.baseMoneyMultiplier = moneyMultiplier;
        this.baseMoneyAdditive = moneyAdditive;

        for (WheelSegment segment : segments) {
            baseSegmentSizes.put(segment, segment.getSize());
        }
    }

    /**
     * Increases the flat bonus.
     *
     * @param amount amount to add
     */
    public void increasePayouts(double amount) {
        this.moneyAdditive += amount;
    }

    /**
     * Shortens each spin. The duration never goes below 0.5 seconds.
     *
     * @param amount seconds to remove
     */
    public void reduceSpinDuration(double amount) {
        this.spinDuration = Math.max(0.5, this.spinDuration - amount);
    }


    /**
     * Makes a segment larger. Ignored if the segment isn't on this wheel or the
     * amount isn't positive.
     *
     * @param segment segment to enlarge
     * @param amount size to add
     */
    public void increaseSegmentSize(WheelSegment segment, double amount) {
        if (segment == null || !segments.contains(segment) || amount <= 0) {
            return;
        }

        segment.setSize(segment.getSize() + amount);
    }

    //Assumes all segment sizes are non-negative and their total is greater than 0
    /**
     * Finds which segment is under the pointer after a spin, based on each
     * segment's share of the wheel.
     *
     * @param finalRotation final angle in degrees
     * @return landed segment, or null if there are none
     */
    public WheelSegment getLandedSegment(double finalRotation) {
        if (segments.isEmpty()) return null;
        /* Based on a fixed pointer at 0 deg, calculates angle based on the
           landing spot of the spinning wheel angle(variable pointer starting at 0 deg)
         */
        double pointerAngle = (360 - (finalRotation % 360)) % 360;
        //Determine how big the circle is
        double totalSize = 0;
        for (WheelSegment segment : segments) {
            totalSize += segment.getSize();
        }

        double cumulativeAngle = 0;
        //Checks what segment gets landed on
        for (WheelSegment segment : segments) {
            //cumulativeAngle is the high end of a segment's range
            /*EX: If the first segment was a 1/4 of the circle, then
            the first iteration of cumulativeAngle would be 90 deg
             */
            cumulativeAngle += 360 * (segment.getSize() / totalSize);
            //if pointer falls between the segment's range return segment
            if (pointerAngle < cumulativeAngle) {
                return segment;
            }
        }

        return segments.get(segments.size() - 1);
    }

    /**
     * Restores the spin duration, multiplier, bonus and segment sizes to their
     * starting values.
     */
    public void resetToBase() {

        this.spinDuration = baseSpinDuration;
        this.moneyMultiplier = baseMoneyMultiplier;
        this.moneyAdditive = baseMoneyAdditive;

        for (WheelSegment segment : segments) {
            segment.setSize(baseSegmentSizes.get(segment));
        }
    }

    /**
     * Increases the multiplier.
     *
     * @param multiplier factor to multiply by
     */
    public void increaseMoneyMultiplier(double multiplier) {
        this.moneyMultiplier *= multiplier;
    }

    // Getters and Setters
    /**
     * Gets the segments.
     *
     * @return segments
     */
    public List<WheelSegment> getSegments() { return segments; }
    /**
     * Gets spin length.
     *
     * @return seconds
     */
    public double getSpinDuration() { return spinDuration; }
    /**
     * Gets the multiplier.
     *
     * @return multiplier
     */
    public double getMoneyMultiplier() { return moneyMultiplier; }
    /**
     * Gets the flat bonus.
     *
     * @return bonus
     */
    public double getMoneyAdditive() { return moneyAdditive; }
}