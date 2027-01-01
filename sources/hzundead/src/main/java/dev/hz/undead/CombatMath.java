package dev.hz.undead;

/** All time intervals are measured against world ticks, including with Sped Up Mobs. */
final class CombatMath {
    static final int PIN_TICKS = 40, LIFT_TICKS = 14, GRACE = 100;
    static final int BILE_DURATION = 30, BILE_REUSE = 160, MAX_POOLS = 48;
    static final double REACH = 7, POOL_RADIUS = 1.28;
    static final double THROW_FORWARD=2.68, THROW_UP=1.06;
    static final float CRIT=3f, BLAST=1.5f;
    static final int GROW=7, FADE=16, QUIET=240;
    static final byte HIT=-89;
    static float ease(float t) { t=Math.clamp(t,0f,1f);return t*t*(3f-2f*t); }
    static float radiusFactor(float age) { return .14f+.86f*ease(age/GROW); }
    static float opacity(float left) { return ease(left/FADE); }
    static boolean retreat(boolean running, double hp) { return !rage(hp) && (running ? hp<.75 : hp<=.50); }
    static boolean rage(double hp) { return hp<=.20; }
    static float headAngle(float degrees,float limit) {
        return Float.isFinite(degrees) ? (float)Math.toRadians(Math.clamp(degrees,-limit,limit)) : 0;
    }
    static boolean alert(long now,long lastSight,long ready) {
        return now>=ready && now-lastSight>=80;
    }
    static float snowLift(int layers,double contactAboveBase) {
        double dy=layers*.125-contactAboveBase;
        return layers>=1 && layers<=8 && dy>.01 && dy<=.13 ? (float)dy : 0;
    }
    static float turn(float start,float goal,float limit) {
        float d=((goal-start)%360+540)%360-180;
        return start+Math.clamp(d,-limit,limit);
    }
    static boolean heal(long elapsed, long sinceHeal, boolean day,boolean safe){
        return elapsed>=QUIET && sinceHeal>=20 && (!day||safe);
    }
    static final int LOW_TUNNEL_STEPS = 14;
    static final byte DIRECT_SPIT=-97, LOB_SPIT=-98;
    static final byte LEFT = -90, RIGHT = -91, VOMIT = -92, DASH = -93, RAM = -94, SWEEP = -95, GUARD = -96;
    static int phase(double fraction) { return fraction <= .30 ? 2 : fraction <= .65 ? 1 : 0; }
    static double beastSpeed(int phase) { return phase==2 ? .60 : phase==1 ? .24 : 0; }
    static double splitSpeed(long age) { return age < 4 ? 1.08 : .87; }
    static double pressure(double t) {
        double p = Math.clamp(t,0,1);
        return p < .16 ? Math.sin(p*Math.PI/.32) : .5+.5*Math.cos((p-.16)*Math.PI/.84);
    }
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
