package dev.hz.undead;

/** Timings in server ticks. No client-authoritative raid progress. */
final class RaidRules {
    static final int SUPPRESSION=20*20, CAPTURE=45*20, WINDOW=180*20;
    enum Tool {
        PICKS(15,30,10,true), DECODER(8,15,6,false), CHARGE(3,5,3,true);
        final int small,large,door; final boolean alarm;
        Tool(int small,int large,int door,boolean alarm){this.small=small;this.large=large;this.door=door;this.alarm=alarm;}
        int ticks(int slots){return 20*(slots==0?door:slots==9?small:large);}
    }
    static boolean superior(int attackers,int defenders){return attackers>0&&attackers>defenders;}
    static boolean overlaps(int x,int z,int radius,int minX,int minZ,int maxX,int maxZ){
        return (long)x+radius>=minX&&(long)x-radius<=maxX&&(long)z+radius>=minZ&&(long)z-radius<=maxZ;
    }
}
