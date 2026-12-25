package algodat.oop;

import java.util.Objects;

/**
 * A place that can be visited. Abstract base of the sample domain model.
 *
 * <p>The natural order is alphabetical by name, so places can be sorted or stored in a search tree.
 */
public abstract class Place implements Comparable<Place> {
    private final String name;
    private int visitMinutes;

    /**
     * Creates a place.
     *
     * @param name non-blank display name
     * @param visitMinutes suggested visit duration, greater than zero
     */
    protected Place(String name, int visitMinutes) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.name = name;
        this.visitMinutes = requirePositive(visitMinutes);
    }

    /** {@return the display name} */
    public String getName() {
        return name;
    }

    /** {@return the suggested visit duration in minutes} */
    public int getVisitMinutes() {
        return visitMinutes;
    }

    /**
     * Replaces the visit minutes.
     *
     * @param visitMinutes new duration, greater than zero
     */
    public void setVisitMinutes(int visitMinutes) {
        this.visitMinutes = requirePositive(visitMinutes);
    }

    /** {@return a one-line description; every subclass supplies its own} */
    public abstract String describe();

    private static int requirePositive(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("visitMinutes must be positive, got " + minutes);
        }
        return minutes;
    }

    @Override
    public final int compareTo(Place other) {
        return name.compareTo(other.name);
    }

    @Override
    public final boolean equals(Object other) {
        return other instanceof Place place && name.equals(place.name);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
