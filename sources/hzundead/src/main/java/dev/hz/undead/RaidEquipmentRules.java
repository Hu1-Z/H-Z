package dev.hz.undead;

/** Data-only contracts for the upcoming raid equipment. Damage balance is deliberately
 * separate, and no new damage is applied until the server integration is ready. */
final class RaidEquipmentRules {
    private RaidEquipmentRules() {}
    static final int TICKS_PER_SECOND=20;
    static final int BAG_HP=50, RAIDER_RESPAWNS=2, RESPAWN_DELAY=120*TICKS_PER_SECOND;
    enum Charge {
        C4(1,5,3), HEAVY(10,10,7);
        final int setupTicks,fuseTicks,cubeSide;
        Charge(int setup,int fuse,int side) {
            setupTicks=setup*TICKS_PER_SECOND;fuseTicks=fuse*TICKS_PER_SECOND;cubeSide=side;
        }
        // Cosmetic only: renderer changes screen tint, never places light or changes block light emission.
        boolean screenFlash(int fuseAgeTicks) {
            return fuseAgeTicks>=0&&fuseAgeTicks<fuseTicks&&fuseAgeTicks%TICKS_PER_SECOND<6;
        }
        boolean contains(int dx,int dy,int dz) {
            int r=cubeSide/2;
            return dx>=-r&&dx<=r&&dy>=-r&&dy<=r&&dz>=-r&&dz<=r;
        }
    }
    enum Bag {
        HOME, RAIDER;
        boolean placementAllowed(boolean ownClaim,boolean hostileClaim) {
            return this==HOME?ownClaim:!hostileClaim;
        }
        boolean respawnAllowed(boolean valid,boolean ownClaim,boolean hostileClaim,boolean offensiveRaid,int uses) {
            if(!valid||!placementAllowed(ownClaim,hostileClaim))return false;
            return this==HOME||offensiveRaid&&uses>=0&&uses<RAIDER_RESPAWNS;
        }
        int respawnDelay(boolean homeUnderRaid) {
            return this==RAIDER||homeUnderRaid?RESPAWN_DELAY:0;
        }
    }
}
