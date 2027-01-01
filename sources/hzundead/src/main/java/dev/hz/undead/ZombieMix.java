package dev.hz.undead;

/** Counts bodies, not mutant spawn-cost units. Round to the nearest fifth. */
final class ZombieMix {
    static final int OTHER=0, NORMAL=1, INFECTED=2;
    static int target(int total){return (int)((Math.max(0L,total)+2)/5);}
    static boolean next(int normal,int infected){return infected<target(normal+infected+1);}
    static int kind(int stored){return stored==NORMAL||stored==INFECTED?stored:OTHER;}
}
