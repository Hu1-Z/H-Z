package dev.hz.undead;

/** Server-side gameplay values. Keep independent of the game for deterministic tests. */
final class EliteRules {
    private EliteRules() {}
    static final int STALKER_WEIGHT = 5;
    static final int WINDUP = 14, RECOVERY = 16;
    static final double MAX_RISE = 3, MAX_RANGE = 8;

    static boolean validWeight(int weight) {
        return weight == 1 || weight == 3 || weight == STALKER_WEIGHT;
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
        CRAWLER(18, 6, 4, 3, .34, .35, 1.20, 4),
        BLISTER(40, 24, 6, 5, .28, .28, 1.20, 6),
        SPLIT(46, 24, 8, 6, .245, .20, 1.20, 7),
        ROTTEN(70, 30, 10, 7, .18, .18, 1.10, 10),
        SPITTER(64, 75, 4, 4, .22, .20, 1.10, 6),
        BRUTE(125, 100, 14, 16, .195, .21, 1.10, 12),
        MUTANT_BRUTE(180, 120, 18, 18, .175, .20, 1.10, 16);

        final double health, damage, speed, pursuit;
        final int warning;
        Mutant(double hp, double baseHp, double hit, double baseHit, double walk, double baseWalk,
               double pursuit, int warning) {
            this.health = hp / baseHp - 1;
            this.damage = hit / baseHit - 1;
            this.speed = walk / baseWalk - 1;
            this.pursuit = pursuit;
            this.warning = warning;
        }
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
