package dev.hz.undead;

/** Rules kept independent of the engine for repeatable regression tests. */
final class SiegeRules {
    static final int MAX_ACTIVE = 64, MAX_PROBES = 8, MAX_HITS = 12, MAX_BREAKS = 2;
    static final int GLASS = 4, DOOR = 12, EXPIRE = 100;

    private SiegeRules() {}
    static boolean glass(String namespace,String path) {
        return namespace.equals("minecraft") && (path.equals("glass") || path.equals("glass_pane")
                || path.equals("tinted_glass") || path.endsWith("_stained_glass") || path.endsWith("_stained_glass_pane"));
    }
    static boolean allowedRegion(boolean safe,boolean marked,boolean enabled) {
        return !safe && (!marked || enabled);
    }
    static int strength(EliteRules.Mutant role,boolean stalker) {
        if(role==EliteRules.Mutant.MUTANT_BRUTE)return 4;
        if(role==EliteRules.Mutant.BRUTE)return 3;
        if(role==EliteRules.Mutant.SPLIT || role==EliteRules.Mutant.ROTTEN || stalker)return 2;
        return 1;
    }
    static int stage(int damage,int limit) { return Math.clamp(damage*10/limit,0,9); }

    // Liang-Barsky slab intersection, including narrow regions crossed in one tick.
    static boolean crosses(double ax,double az,double bx,double bz,double minX,double minZ,double maxX,double maxZ) {
        double lo=0,hi=1;
        double dx=bx-ax,dz=bz-az;
        if(Math.abs(dx)<1e-10){if(ax<minX || ax>maxX)return false;}
        else{
            double a=(minX-ax)/dx,b=(maxX-ax)/dx;
            lo=Math.max(lo,Math.min(a,b));hi=Math.min(hi,Math.max(a,b));
        }
        if(Math.abs(dz)<1e-10){if(az<minZ || az>maxZ)return false;}
        else{
            double a=(minZ-az)/dz,b=(maxZ-az)/dz;
            lo=Math.max(lo,Math.min(a,b));hi=Math.min(hi,Math.max(a,b));
        }
        return lo<=hi;
    }
}
