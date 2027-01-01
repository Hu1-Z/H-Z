package hz.performance.foliage;

/** A lower-bound filter for a strictly ascending top-K selection. */
public final class NearestCandidateGate {
    private NearestCandidateGate() {}

    /**
     * Visibility can only leave the raw score unchanged or increase it.
     * If even the lower bound cannot beat the final slot, visibility is irrelevant.
     * Keep the original strict comparison for ties; NaN takes the original path.
     */
    public static boolean canSkipVisibility(double rawDistance, double worstDistance) {
        return rawDistance >= worstDistance;
    }
}
