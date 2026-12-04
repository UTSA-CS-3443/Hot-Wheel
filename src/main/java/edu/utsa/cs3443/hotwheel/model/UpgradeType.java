package edu.utsa.cs3443.hotwheel.model;

/**
 * The kinds of upgrades available. The type decides how an upgrade changes the
 * wheel.
 */
public enum UpgradeType {
    /** Shortens how long each spin takes. */
    SPIN_DURATION,
    /** Multiplies the money earned from spins. */
    MONEY_MULTIPLIER,
    /** Enlarges a chosen segment so it is landed on more often. */
    SEGMENT_SIZE,
    /** Adds a flat amount of money to each payout. */
    PAYOUT_BOOST
}