package dev.hz.undead;

import java.util.EnumSet;
import static dev.hz.undead.EliteRules.SoundClass.*;

final class EliteRulesTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static void run() {
        check(EliteRules.ammo("22wmr") == SMALL && EliteRules.ammo("9mm") == SIDEARM
                && EliteRules.ammo("556x45") == RIFLE && EliteRules.ammo("50bmg") == HEAVY, "TACZ profiles");
        check(EliteRules.ammo(null) == UNKNOWN && EliteRules.ammo("custom") == UNKNOWN
                && UNKNOWN.radius(false) == 80 && UNKNOWN.radius(true) == 40, "unknown ammo");
        for (boolean quiet : new boolean[]{false,true})
            check(SMALL.radius(quiet) < SIDEARM.radius(quiet) && SIDEARM.radius(quiet) < RIFLE.radius(quiet)
                    && RIFLE.radius(quiet) < HEAVY.radius(quiet) && HEAVY.radius(quiet) < NightThreatMath.explosionRange(1),
                    "ordered radii");
        for (var group : EliteRules.SoundClass.values())
            check(group.radius(true) > 0 && group.radius(true) < group.radius(false), "suppression " + group);
        for (int w = -2; w <= 8; w++)
            check(EliteRules.validWeight(w) == (w == 1 || w == 3 || w == 5), "ledger weight " + w);
        check(EliteRules.STALKER_WEIGHT == 5, "stalker weight");
        for (Preset p : Preset.values())
            check(EliteRules.stalkerRegion(p) == EnumSet.of(Preset.CITY, Preset.MILITARY, Preset.OUTBREAK).contains(p), "biome " + p);
        check(!EliteRules.darkHours(12999) && EliteRules.darkHours(13000) && EliteRules.darkHours(22999)
                && !EliteRules.darkHours(23000) && !EliteRules.darkHours(24000) && EliteRules.darkHours(42000), "time");
        var profiles = EnumSet.noneOf(EliteRules.Mutant.class);
        for (String name : new String[]{"crawler","blister_zombie","rotten_mutant","split_head_zombie",
                "spitter","zombie_brute","mutant_brute"}) {
            var profile = EliteRules.mutant(name);
            check(profile != null && profiles.add(profile) && profile.warning > 0, "unique profile " + name);
        }
        check(EliteRules.mutant("zombie") == null, "untouched vanilla mob");
        check(LeapArc.solve(8.01,0) == null && LeapArc.solve(5,3.1) == null && LeapArc.solve(7,-3) == null
                && LeapArc.solve(2,0) == null && LeapArc.solve(Double.NaN,0) == null, "unsafe leap");
        for (double range : new double[]{5,6,7,8}) for (double rise : new double[]{-2,0,1,2,3}) {
            var arc = LeapArc.solve(range, rise);
            check(arc != null, "missing valid arc");
            double x=0, y=0, dx=arc.horizontal(), dy=arc.vertical(), peak=0;
            for(int t=1;t<=arc.ticks();t++) {
                x+=dx; y+=dy; peak=Math.max(peak,y);
                dx*=.91; dy=(dy-.08)*.98;
                check(Math.abs(x-arc.forward(t)) < 1e-6 && Math.abs(y-arc.up(t)) < 1e-6, "sweep integration");
            }
            check(Math.abs(x-range)<1e-6 && Math.abs(y-rise)<1e-6 && peak<3.25, "landing " + range + "/" + rise);
        }
        System.out.println("Elite profiles, weapon noise, population weights, spawn gates and 20 leap arcs passed");
    }
}
