package dev.hz.undead;

import java.util.ArrayList;
import java.util.List;

/** Stable recipe IDs, used by both items and regression tests. No biome rolls. */
final class HordePlan {
    static final String ZOMBIE="minecraft:zombie", CRAWLER="mutantszombies:crawler",
        BLISTER="mutantszombies:blister_zombie", ROTTEN="mutantszombies:rotten_mutant",
        SPLIT="mutantszombies:split_head_zombie", SPITTER="mutantszombies:spitter",
        BRUTE="mutantszombies:zombie_brute", STALKER="hzundead:night_stalker", INFECTED="hzundead:infected_variant";
    static final List<String> TYPES=List.of(ZOMBIE,CRAWLER,BLISTER,ROTTEN,SPLIT,SPITTER,BRUTE,STALKER,INFECTED);
    private static final int[][] COUNTS={
        {0,0,0,0,0,0,0,1,0},
        {4,1,0,0,0,0,0,0,0},
        {3,1,1,1,0,0,0,0,1},
        {4,0,2,1,0,1,0,0,2},
        {3,2,0,0,2,1,1,0,3},
        {4,2,0,0,2,0,1,1,4},
        {0,0,0,0,0,0,0,0,1}
    };
    static int[] counts(int level){return COUNTS[level].clone();}
    // Large bodies first, while all placements are still available.
    static List<String> members(int level){
        int[] counts=counts(level);List<String> result=new ArrayList<>();
        for(int i=counts.length-2;i>=0;i--)for(int n=0;n<counts[i];n++)result.add(TYPES.get(i));
        for(int n=0;n<counts[8];n++)result.add(INFECTED);
        return List.copyOf(result);
    }
    record Offset(int x,int z){}
    static List<Offset> offsets(int radius){
        List<Offset> result=new ArrayList<>();
        for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++)
            if(x*x+z*z<=radius*radius)result.add(new Offset(x,z));
        result.sort(java.util.Comparator.comparingInt(p->p.x*p.x+p.z*p.z));
        return List.copyOf(result);
    }
}
