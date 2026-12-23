package hz.performance.profile;

/** Local, reversible upper bounds for decorative effects. Smaller upstream limits always win. */
public enum VisualProfile {
    QUALITY(Integer.MAX_VALUE, Integer.MAX_VALUE, Float.POSITIVE_INFINITY, true, true, 1),
    BALANCED(750, 12, 1.0f, false, true, 4),
    PERFORMANCE(250, 8, 0.6f, false, false, 0);

    private final int amount, distance, groundSnowEvery;
    private final float storm;
    private final boolean leaves, streaks;

    VisualProfile(int amount, int distance, float storm, boolean leaves, boolean streaks, int snowEvery) {
        this.amount = amount;
        this.distance = distance;
        this.storm = storm;
        this.leaves = leaves;
        this.streaks = streaks;
        this.groundSnowEvery = snowEvery;
    }
    public int amount(int original) { return this == QUALITY ? original : Math.min(original,amount); }
    public int distance(int original) { return this == QUALITY ? original : Math.min(original,distance); }
    public float storm(float original) { return this == QUALITY ? original : Math.min(original,storm); }
    public boolean leaves() { return leaves; }
    public boolean streaks() { return streaks; }
    public int groundSnowEvery() { return groundSnowEvery; }
    public boolean allowGroundSnow(int sequence) {
        return groundSnowEvery != 0 && Math.floorMod(sequence,groundSnowEvery)==0;
    }
}
