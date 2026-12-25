package algodat.oop;

/** A beach, which may or may not be suitable for surfing. */
public final class Beach extends Place {
    private final boolean surfSpot;

    /**
     * Creates a beach.
     *
     * @param name display name
     * @param visitMinutes suggested visit duration
     * @param surfSpot whether the beach is a surf spot
     */
    public Beach(String name, int visitMinutes, boolean surfSpot) {
        super(name, visitMinutes);
        this.surfSpot = surfSpot;
    }

    /** {@return whether the beach is a surf spot} */
    public boolean isSurfSpot() {
        return surfSpot;
    }

    @Override
    public String describe() {
        String activity = surfSpot ? "surfing" : "swimming";
        return getName() + " (beach, " + activity + ", " + getVisitMinutes() + " min)";
    }
}
