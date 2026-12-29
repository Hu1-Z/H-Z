package dev.hz.undead;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

final class SecurityConfig {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue AUTO_CLOSE;
    static {
        var b=new ModConfigSpec.Builder();
        AUTO_CLOSE=b.comment("Delay before a steel door closes automatically, ticks (20 per second)").defineInRange("doorAutoCloseTicks",60,20,200);
        SPEC=b.build();
    }
    static void register(ModContainer c){c.registerConfig(ModConfig.Type.SERVER,SPEC,"hzundead-security-server.toml");}
    static int autoClose(){return AUTO_CLOSE.get();}
}
