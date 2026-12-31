package dev.hz.undead;

/** Stateless bounds and rate-limit policy; shared by server and regression tests. */
final class LockRules {
    static final int MAX_FAILURES=5;
    static final long COOLDOWN_TICKS=600;
    static boolean controlDistance(int dx,int dy,int dz,int radius){
        return Math.abs((long)dx)<=radius&&Math.abs((long)dy)<=radius&&Math.abs((long)dz)<=radius&&
            (long)dx*dx+(long)dy*dy+(long)dz*dz<=(long)radius*radius;
    }
    static int nextFailures(int failures){return Math.min(MAX_FAILURES, Math.max(0,failures)+1);}
    static boolean locked(long now,long until){return now<until;}
}
