package dev.hz.undead;

/** Free-flight estimate for vanilla living entities. Actual movement stays under server physics. */
record LeapArc(int ticks, double horizontal, double vertical) {
    private static final double DRAG = .91, VERTICAL_DRAG = .98, GRAVITY = .08;
    private static double series(double drag, int steps) { return (1 - Math.pow(drag, steps)) / (1 - drag); }

    static LeapArc solve(double distance, double rise) {
        if (!Double.isFinite(distance) || !Double.isFinite(rise) || rise < -2 || rise > EliteRules.MAX_RISE
                || distance > EliteRules.MAX_RANGE || distance < (rise > 1 ? 2.5 : 5)) return null;
        int ticks = rise > 2 ? 11 : rise > 1 ? 13 : 15;
        double sum = series(VERTICAL_DRAG, ticks);
        double vy = (rise + GRAVITY * VERTICAL_DRAG / (1 - VERTICAL_DRAG) * (ticks - sum)) / sum;
        return new LeapArc(ticks, distance / series(DRAG, ticks), vy);
    }
    double forward(int tick) { return horizontal * series(DRAG, tick); }
    double up(int tick) {
        double sum = series(VERTICAL_DRAG, tick);
        return vertical * sum - GRAVITY * VERTICAL_DRAG / (1 - VERTICAL_DRAG) * (tick - sum);
    }
}
