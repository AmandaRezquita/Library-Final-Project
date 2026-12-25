package algodat.oop;

/** A mountain with a summit elevation. */
public final class Mountain extends Place {
    private final int elevationMeters;

    /**
     * Creates a mountain.
     *
     * @param name display name
     * @param visitMinutes suggested visit duration
     * @param elevationMeters summit elevation in meters
     */
    public Mountain(String name, int visitMinutes, int elevationMeters) {
        super(name, visitMinutes);
        this.elevationMeters = elevationMeters;
    }

    /** {@return the summit elevation in meters} */
    public int getElevationMeters() {
        return elevationMeters;
    }

    @Override
    public String describe() {
        return getName() + " (mountain, " + elevationMeters + " m, " + getVisitMinutes() + " min)";
    }
}
