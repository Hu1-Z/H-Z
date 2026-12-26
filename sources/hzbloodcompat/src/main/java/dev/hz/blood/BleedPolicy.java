package dev.hz.blood;

public final class BleedPolicy {
    private BleedPolicy() {}
    public static int clamp(int severity) { return Math.clamp(severity,0,3); }
    // Missing sync is deliberately dry. Other entities retain the original visual behavior.
    public static boolean allows(boolean player,int severity) { return !player || severity>0; }
}
