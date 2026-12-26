package dev.hz.blood;

public final class BleedPolicy {
    private BleedPolicy() {}
    public static int clamp(int severity) { return Math.clamp(severity,0,3); }
    /** Repeat only the original visual emission, never the medical tick or blood-loss update. */
    public static void repeatDrip(int severity, java.util.function.IntConsumer emit) {
        int copies=clamp(severity);
        for(int i=0;i<copies;i++)emit.accept(copies);
    }
    // Missing sync is deliberately dry. Other entities retain the original visual behavior.
    public static boolean allows(boolean player,int severity) { return !player || severity>0; }
}
