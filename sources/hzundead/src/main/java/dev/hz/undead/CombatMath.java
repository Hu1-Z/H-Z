package dev.hz.undead;

/** All time intervals are measured against world ticks, including with Sped Up Mobs. */
final class CombatMath {
    static final int PIN_TICKS = 40, LIFT_TICKS = 14, GRACE = 100;
    static final int BILE_DURATION = 30, BILE_REUSE = 160, MAX_POOLS = 48;
    static final double REACH = 7, POOL_RADIUS = 1.28;
    private CombatMath() {}
    static double ramSpeed(long elapsed) { return Math.min(.82, .34 + .045 * Math.max(0,elapsed)); }
    static boolean inJet(double along, double lateralSquared) {
        double radius = .43 + .19 * along;
        return along >= 0 && along <= REACH && lateralSquared <= radius * radius;
    }
    static boolean canLeap(double distance, double rise) {
        return Double.isFinite(distance) && Double.isFinite(rise) && rise >= -2 && rise <= EliteRules.MAX_RISE
                && distance >= 2.25 && distance <= EliteRules.MAX_RANGE;
    }
    static int poolDuration(int roll) { return 100 + Math.clamp(roll, 0, 100); }
    static double escapeDamage(boolean pin) { return pin ? 7 : 12; }
    static boolean regen(long age, float current, float max) {
        return age >= 80 && current > 0 && current < max;
    }
}
