package dev.hz.undead;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

final class SecurityConfig {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue AUTO_CLOSE, GRACE, DOORS, COLLAPSE, INTERVAL;
    static {
        var b=new ModConfigSpec.Builder();
        AUTO_CLOSE=b.comment("Delay before a steel door closes automatically, ticks (20 per second)").defineInRange("doorAutoCloseTicks",60,20,200);
        GRACE=b.defineInRange("hearthDecayGraceSeconds",3600,0,604800);
        DOORS=b.defineInRange("hearthDoorDelaySeconds",300,0,604800);
        COLLAPSE=b.defineInRange("hearthCollapseDelaySeconds",600,0,604800);
        INTERVAL=b.defineInRange("hearthHealthIntervalSeconds",5,1,3600);
        SPEC=b.build();
    }
    static void register(ModContainer c){c.registerConfig(ModConfig.Type.SERVER,SPEC,"hzundead-security-server.toml");}
    static int autoClose(){return AUTO_CLOSE.get();}
    static long grace(){return GRACE.get()*20L;}
    static long doors(){return DOORS.get()*20L;}
    static long collapse(){return COLLAPSE.get()*20L;}
    static long interval(){return INTERVAL.get()*20L;}
}
