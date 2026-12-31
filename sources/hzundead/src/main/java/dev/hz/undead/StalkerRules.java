package dev.hz.undead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Pure rules shared by the server goal, the client controller and regression tests. */
final class StalkerRules {
    private StalkerRules() {}
    static final int RADIUS = 32;
    static boolean withinRadius(double distanceSquared) {
        return distanceSquared <= RADIUS * RADIUS;
    }

    // A 0.88-wide body has only 0.06 blocks on either side in a centred doorway.
    static boolean missedTurn(double offset, double lateral, double forward, boolean stuck) {
        if (stuck) return Math.abs(offset) <= 1.55;
        // Leave a normal turn alone. Catch sideways motion just before or just past the opening.
        double speed = Math.abs(lateral);
        if (speed < .10 || speed <= forward || forward < -.12) return false;
        return Math.abs(offset) <= .38 || (offset * lateral > 0 && Math.abs(offset) <= Math.min(.85, speed * 3));
    }

    static final int STALL = 18;
    record Column(int x, int z) {
        int distance2() { return x*x + z*z; }
        // Dense near the mob. Check a coarser grid farther away, then fill every gap.
        int pass() { return distance2() <= 36 || ((x | z) & 1) == 0 ? 0 : 1; }
    }
    static final List<Column> COLUMNS = columns();
    private static List<Column> columns() {
        var list = new ArrayList<Column>();
        for (int x=-RADIUS; x<=RADIUS; x++) for (int z=-RADIUS; z<=RADIUS; z++) {
            var cell = new Column(x,z);
            // The origin need not be centred on its block. Check the exact radius in world space.
            if (cell.distance2() <= (RADIUS+1)*(RADIUS+1)) list.add(cell);
        }
        list.sort(Comparator.comparingInt(Column::pass).thenComparingInt(Column::distance2));
        return List.copyOf(list);
    }

    // One small fan per attempt. Intermediate waypoints never grant rest or healing.
    static final List<Column> PROBES = probes();
    static final float DUCK_HEIGHT=1.94f;
    private static List<Column> probes(){
        var out=new ArrayList<Column>();
        for(int radius:new int[]{6,12,22})for(int i=0;i<12;i++){
            double angle=i*Math.PI/6;
            out.add(new Column((int)Math.round(radius*Math.cos(angle)),(int)Math.round(radius*Math.sin(angle))));
        }
        return List.copyOf(out);
    }
    static boolean probeDue(long waiting,boolean pressure){
        return waiting >= (pressure ? 2 : 5);
    }
    static double probeCost(double distance,double away,double forward,int light,boolean roof,boolean backtrack){
        return (roof?0:26) + 2*light + Math.abs(distance-12)*.7
                - Math.clamp(away,-8,8)*1.5 - forward*6 + (backtrack?48:0);
    }
    enum LightLimit {
        DAY_REST(8,8), INDOOR_COMBAT(11,8), NIGHT_COVER(11,7);

        private final int sky, block;
        LightLimit(int sky,int block){this.sky=sky;this.block=block;}

        boolean accepts(int skyFeet,int skyHead,int blockFeet,int blockHead){
            return Math.max(skyFeet,skyHead)<=sky && Math.max(blockFeet,blockHead)<=block;
        }
    }
    static boolean discovered(double distance2,double gaze,boolean attacked,boolean engaged) {
        return distance2<=256 && (engaged || attacked || distance2<=16 || gaze>=.4);
    }
    static boolean cornered(boolean route, long stalled, long waiting, boolean blocked) {
        return blocked || (route ? stalled >= 7 : waiting >= 4);
    }
    static final double FLEE_SPEED = 1.78;
    static final double HIDE_DISTANCE = 16;
    static boolean separated(double dx, double dz) {
        return dx*dx + dz*dz >= HIDE_DISTANCE*HIDE_DISTANCE;
    }
    // Gap between the two bodies, not centre distance. Never extrapolate a hidden target.
    static boolean clawReach(double gapX,double gapZ,double feet,double top,boolean movingAway) {
        double reach = movingAway ? 1.74 : 1.56;
        return feet <= 1.3 && top >= .27 && gapX*gapX + gapZ*gapZ <= reach*reach;
    }
    static double smooth(double previous, double displacement) {
        if (!Double.isFinite(displacement) || displacement > 4) return 0;
        if (displacement < .008) return previous < .08 ? 0 : previous * .24;
        return previous * .36 + displacement * .64;
    }
    static double tempo(double speed, int ticks, double stride) {
        return Math.clamp(speed * ticks / stride, .50, 2.65);
    }
    // Gecko's elapsed time is relative to the beginning of a clip. Scale only the new
    // interval, so a change of speed cannot rewind the animation or skip half a cycle.
    static final class Clock {
        private double last, phase;
        double advance(double elapsed, double rate) {
            if (elapsed <= 0 || elapsed < last) last = phase = 0;
            phase += (elapsed - last) * rate;
            last = elapsed;
            return phase;
        }
    }
}
