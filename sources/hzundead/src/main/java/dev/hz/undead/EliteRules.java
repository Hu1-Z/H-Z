package dev.hz.undead;

/** Server-side gameplay values. Keep independent of the game for deterministic tests. */
final class EliteRules {
    private EliteRules() {}
    static final int MUTANT_WEIGHT = 2, STALKER_WEIGHT = 4;
    static final int RECOVERY = 4;
    static final double MAX_RISE = 3, MAX_RANGE = 10;

    static boolean validWeight(int weight) {
        return weight == 1 || weight == MUTANT_WEIGHT || weight == STALKER_WEIGHT;
    }

    static int savedWeight(int schema,int weight) {
        if(schema>=4) return validWeight(weight)?weight:0;
        return switch(weight) {
            case 1 -> 1;
            case 3 -> MUTANT_WEIGHT;
            case 5 -> STALKER_WEIGHT;
            default -> 0;
        };
    }

    static boolean darkHours(long dayTime) {
        long time = Math.floorMod(dayTime, 24000L);
        return time >= 13000 && time < 23000;
    }

    static boolean stalkerRegion(Preset preset) {
        return preset == Preset.CITY || preset == Preset.MILITARY || preset == Preset.OUTBREAK;
    }

    enum SoundClass {
        SMALL(32), SIDEARM(48), RIFLE(72), HEAVY(96), UNKNOWN(80);
        final int radius;
        SoundClass(int radius) { this.radius = radius; }
        int radius(boolean suppressed) { return suppressed ? radius / 2 : radius; }
    }

    static SoundClass ammo(String path) {
        if (path == null) return SoundClass.UNKNOWN;
        return switch (path) {
            case "22wmr", "22lr" -> SoundClass.SMALL;
            case "9mm", "45acp", "46x30", "57x28", "762x25", "357mag" -> SoundClass.SIDEARM;
            case "545x39", "556x45", "58x42", "762x39", "300blk", "6x43", "12g" -> SoundClass.RIFLE;
            case "308", "30_06", "338", "45_70", "50bmg", "50ae", "500mag", "68x51fury",
                 "762x54", "792x57", "40mm", "rpg_rocket" -> SoundClass.HEAVY;
            default -> SoundClass.UNKNOWN;
        };
    }

    // Relative multipliers against the imported mutant attributes. Keep third-party buffs.
    enum Mutant {
        CRAWLER(32, 6, 5, 3, .405, .35, 1.22, 12),
        BLISTER(68, 24, 6, 5, .325, .28, 1.24, 14),
        SPLIT(72, 24, 8, 6, .29, .20, 1.23, 11),
        ROTTEN(108, 30, 10, 7, .20, .18, 1.13, 16),
        SPITTER(84, 75, 4, 4, .235, .20, 1.12, 16),
        BRUTE(200, 100, 14, 16, .255, .21, 1.17, 16),
        MUTANT_BRUTE(180, 120, 18, 18, .175, .20, 1.10, 18);

        final double health, damage, speed, pursuit;
        final int interval;
        Mutant(double hp, double baseHp, double hit, double baseHit, double walk, double baseWalk,
               double pursuit, int interval) {
            this.health = hp / baseHp - 1;
            this.damage = hit / baseHit - 1;
            this.speed = walk / baseWalk - 1;
            this.pursuit = pursuit;
            this.interval = interval;
        }
    }

    static boolean common(Mutant role) {
        return role==Mutant.CRAWLER||role==Mutant.BLISTER||role==Mutant.ROTTEN||role==Mutant.SPLIT
                ||role==Mutant.SPITTER||role==Mutant.BRUTE;
    }
    static boolean ducking(Mutant role) {
        return role==Mutant.BLISTER||role==Mutant.ROTTEN||role==Mutant.SPLIT;
    }
    // Roll denominator for the common variants BEFORE population/path/visibility work.
    // 0 = disallowed, 1 = no roll, 2 = half, 4 = quarter, 16 = scarce crawler.
    static int commonRegion(Preset preset,Mutant role) {
        if(!common(role))return 0;
        return switch(preset) {
            case OUTBREAK -> 1;
            case MILITARY -> 2;
            case CITY -> 4;
            case VILLAGE -> role==Mutant.CRAWLER?16:0;
            case FOREST,SAFE -> 0;
        };
    }
    static boolean regionRoll(int denominator,int roll) {
        return denominator>0 && roll==0;
    }
    // Preserve the combined common-infected pool mass. Relative to zombie=100:
    // crawler, blister, rotten, split, spitter, brute. Largest remainder rounding.
    static int[] commonWeights(int total,boolean[] present) {
        int[] ratio={100,80,55,35,20,10,5},result=new int[7],remainders=new int[7];
        int sum=0;for(int i=0;i<ratio.length;i++)if(present[i])sum+=ratio[i];
        if(total<=0||sum==0)return result;
        int left=total;
        for(int i=0;i<ratio.length;i++)if(present[i]){
            long scaled=(long)total*ratio[i];
            result[i]=(int)(scaled/sum);remainders[i]=(int)(scaled%sum);left-=result[i];
        }else remainders[i]=-1;
        while(left-->0){int best=0;for(int i=1;i<ratio.length;i++)if(remainders[i]>remainders[best])best=i;
            result[best]++;remainders[best]=-1;}
        return result;
    }

    static Mutant mutant(String path) {
        return switch (path) {
            case "crawler" -> Mutant.CRAWLER;
            case "blister_zombie" -> Mutant.BLISTER;
            case "split_head_zombie" -> Mutant.SPLIT;
            case "rotten_mutant" -> Mutant.ROTTEN;
            case "spitter" -> Mutant.SPITTER;
            case "zombie_brute" -> Mutant.BRUTE;
            case "mutant_brute" -> Mutant.MUTANT_BRUTE;
            default -> null;
        };
    }
}
