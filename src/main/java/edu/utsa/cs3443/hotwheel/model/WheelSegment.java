package edu.utsa.cs3443.hotwheel.model;

/**
 * One slice of the wheel, with a name, a payout and a size. Larger segments
 * are landed on more often.
 */
public class WheelSegment {
    /** Size relative to the other segments. */
    private double size;
    /** Payout before bonuses and multipliers. */
    private double value;
    /** Segment name. */
    private String label;

    /**
     * Creates a segment.
     *
     * @param size relative size
     * @param value base payout
     * @param label segment name
     */
    public WheelSegment(double size, double value, String label) {
        this.size = size;
        this.value = value;
        this.label = label;
    }

    /**
     * Gets the size.
     *
     * @return size
     */
    public double getSize() { return size; }
    /**
     * Sets the size.
     *
     * @param size new size
     */
    public void setSize(double size) { this.size = size; }

    /**
     * Gets the payout.
     *
     * @return payout
     */
    public double getValue() { return value; }
    /**
     * Sets the payout.
     *
     * @param value new payout
     */
    public void setValue(double value) { this.value = value; }

    /**
     * Gets the name.
     *
     * @return name
     */
    public String getLabel() { return label; }
    /**
     * Sets the name.
     *
     * @param label new name
     */
    public void setLabel(String label) { this.label = label; }
}