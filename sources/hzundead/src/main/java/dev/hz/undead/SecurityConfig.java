package dev.hz.undead;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

final class SecurityConfig {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue LIMIT,RADIUS,AUTO_CLOSE;
    static {
        var b=new ModConfigSpec.Builder();
        LIMIT=b.comment("Maximum control doors per hearth, not all steel doors").defineInRange("maxControlDoors",3,1,16);
        RADIUS=b.comment("Maximum Euclidean distance from a hearth to a control door, in blocks").defineInRange("controlDoorRadius",6,1,16);
        AUTO_CLOSE=b.comment("Delay before a steel door closes automatically, ticks (20 per second)").defineInRange("doorAutoCloseTicks",60,20,200);
        SPEC=b.build();
    }
    static void register(ModContainer c){c.registerConfig(ModConfig.Type.SERVER,SPEC,"hzundead-security-server.toml");}
    static int limit(){return LIMIT.get();}
    static int radius(){return RADIUS.get();}
    static int autoClose(){return AUTO_CLOSE.get();}
}
