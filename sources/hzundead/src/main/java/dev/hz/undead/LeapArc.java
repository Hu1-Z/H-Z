package dev.hz.undead;

/** Free-flight estimate for vanilla living entities. Actual movement stays under server physics. */
record LeapArc(int ticks, double horizontal, double vertical) {
    private static final double DRAG = .91, VERTICAL_DRAG = .98, GRAVITY = .08;
    private static double series(double drag, int steps) { return (1 - Math.pow(drag, steps)) / (1 - drag); }

    static LeapArc solve(double distance, double rise) {
        if (!CombatMath.canLeap(distance,rise)) return null;
        return solve(distance,rise,rise > 2 ? 11 : rise > 1 ? 13 : distance < 5 ? 10 : 15);
    }
    static LeapArc low(double distance, double rise) {
        if (!CombatMath.canLeap(distance,rise) || distance>7 || rise>1 || rise<-.5) return null;
        return solve(distance,rise,8);
    }
    static LeapArc ledge(double distance,double rise,int ticks){
        if(distance<1.6||distance>12||rise<1.1||rise>7||ticks<18||ticks>32)return null;
        LeapArc a=solve(distance,rise,ticks);
        if(a.vertical>1.65||a.horizontal>1.05||a.up(ticks)>a.up(ticks-1))return null;
        // Prefer a controlled retreat and a lower jump to a towering overshoot.
        for(int i=1;i<=ticks;i++)if(a.up(i)>rise+3.5)return null;
        return a;
    }
    /** Smaller controlled leap for an infected/crawler, not the Jumper's combat pounce. */
    static LeapArc shortLedge(double distance,double rise,int ticks) {
        if(distance<.75||distance>4.6||rise<-.60||rise>3.0||ticks<10||ticks>24)return null;
        LeapArc a=solve(distance,rise,ticks);
        if(a.horizontal>.68||a.vertical>1.02||a.vertical<.22||a.up(ticks)>a.up(ticks-1))return null;
        for(int i=1;i<=ticks;i++)if(a.up(i)>3.45||a.up(i)>Math.max(rise,0)+1.70)return null;
        return a;
    }
    private static LeapArc solve(double distance, double rise, int ticks) {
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
