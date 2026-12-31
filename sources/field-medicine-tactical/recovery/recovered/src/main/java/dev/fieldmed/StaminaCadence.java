package dev.fieldmed;

/** A player-local monotonic clock. Entity tickCount can reset or be modified by other mods. */
final class StaminaCadence {
    static final long NEVER=-10_000;
    private static final long HEARTBEAT=20;
    private long clock;
    private long loadAt=NEVER,packetAt=NEVER;
    long tick(){return ++clock;}
    boolean refreshLoad(boolean dirty){long age=clock-loadAt;return age>=20||(dirty&&age>=2);}
    void loaded(){loadAt=clock;}
    boolean shouldSend(boolean changed,boolean lockChanged){
        long age=clock-packetAt;
        return age>=HEARTBEAT||lockChanged||changed&&age>=4;
    }
    void sent(){packetAt=clock;}
    void resync(){packetAt=loadAt=NEVER;}
}
