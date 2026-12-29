package dev.hz.undead;

/** Timings in server ticks. No client-authoritative raid progress. */
final class RaidRules {
    static final int PHASE=20*20, PHASES=3, CAPTURE=PHASE*PHASES, WINDOW=300*20, RESPAWN=120*20;
    static final String[] PHASE_NAMES={"Подавление защиты","Взятие под контроль","Закрепление контроля"};
    enum Tool {
        PICKS(45,60,30), DECODER(30,40,20), CHARGE(10,15,8);
        final int small,large,door;
        Tool(int small,int large,int door){this.small=small;this.large=large;this.door=door;}
        int ticks(int slots){return 20*(slots==0?door:slots==9?small:large);}
    }
    static boolean overlaps(int x,int z,int radius,int minX,int minZ,int maxX,int maxZ){
        return (long)x+radius>=minX&&(long)x-radius<=maxX&&(long)z+radius>=minZ&&(long)z-radius<=maxZ;
    }
}
