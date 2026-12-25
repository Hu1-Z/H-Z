package dev.hz.undead;

import java.util.Locale;

enum Preset {
    SAFE(0,0,0,0), FOREST(4,0,72,10), VILLAGE(8,1,48,15),
    CITY(14,5,48,15), MILITARY(20,8,36,20), OUTBREAK(25,12,24,25);
    final int density, eliteChance, unseenHours, recoveryPercent;
    Preset(int density, int eliteChance, int unseenHours, int recoveryPercent) {
        this.density=density; this.eliteChance=eliteChance;
        this.unseenHours=unseenHours; this.recoveryPercent=recoveryPercent;
    }
    static Preset parse(String s) { return valueOf(s.toUpperCase(Locale.ROOT)); }
}
