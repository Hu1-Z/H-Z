package dev.hz.undead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Pure rules shared by the server goal, the client controller and regression tests. */
final class StalkerRules {
    private StalkerRules() {}
    static final int RADIUS = 32;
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

    static boolean cornered(boolean route, long stalled, long waiting, boolean blocked) {
        return blocked || (route ? stalled >= 7 : waiting >= 4);
    }
    static double fleeSpeed(double movement) {
        // Includes sprint, rage and night bonuses. Never compensate for slowness by speeding up.
        return Math.min(1.78, .64 / Math.max(.01, movement));
    }
    static double smooth(double previous, double displacement) {
        if (!Double.isFinite(displacement) || displacement > 1.5) return 0;
        if (displacement < .008) return previous < .08 ? 0 : previous * .24;
        return previous * .36 + displacement * .64;
    }
    static double tempo(double speed, int ticks, double stride) {
        return Math.clamp(speed * ticks / stride, .50, 1.95);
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
