package hz.performance.map;

/** Preserve Xaero's original shorter limits; cap only during normal gameplay. */
public final class MapBudget {
    private MapBudget() {}
    public static long limit(long originalMillis, boolean inGameplay, int budgetMicros) {
        if (!inGameplay || budgetMicros <= 0) return originalMillis;
        // Xaero converts this value to a nanosecond budget by multiplying by 86960.
        long cap = Math.max(1L, (long) budgetMicros * 1000L / 86960L);
        return Math.min(originalMillis, cap);
    }
}
