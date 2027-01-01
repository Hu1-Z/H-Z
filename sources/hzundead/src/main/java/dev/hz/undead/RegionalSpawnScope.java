package dev.hz.undead;
public final class RegionalSpawnScope {
    private static final ThreadLocal<Boolean> ACTIVE=ThreadLocal.withInitial(()->false);
    private RegionalSpawnScope(){}
    public static void enter(boolean overworld){ACTIVE.set(overworld);}
    public static boolean active(){return ACTIVE.get();}
    public static void leave(){ACTIVE.remove();}
}
