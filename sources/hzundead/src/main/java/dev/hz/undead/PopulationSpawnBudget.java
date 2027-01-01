package dev.hz.undead;

/** Bounded headroom above vanilla's dimension monster budget: regional caps
 * and spawn credits still gate every accepted infected. No chunk tickets. */
public final class PopulationSpawnBudget {
    private PopulationSpawnBudget(){}
    public static int limit(int vanilla){
        if(vanilla<=0)return 0;
        return vanilla+Math.min(64,Math.max(1,vanilla/2));
    }
    public static boolean allow(int count,int vanilla){
        return vanilla>0&&count<limit(vanilla);
    }
}
