package dev.hz.undead;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

final class TeamConfig {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue TAG_LENGTH,MEMBERS;
    static {
        ModConfigSpec.Builder b=new ModConfigSpec.Builder();
        b.push("teams");
        TAG_LENGTH=b.comment("Maximum public tag length. Minimum is 2. Existing teams retain their tag until changed.")
            .defineInRange("maxTagLength",5,2,TeamBook.MAX_TAG);
        MEMBERS=b.comment("Maximum members per team, including leader. Existing members are not expelled if reduced.")
            .defineInRange("maxMembers",32,1,TeamBook.MAX_MEMBERS);
        b.pop();SPEC=b.build();
    }
    static int tagLength(){return TAG_LENGTH.get();}
    static int memberLimit(){return MEMBERS.get();}
    static void register(ModContainer container){container.registerConfig(ModConfig.Type.SERVER,SPEC,"hzundead-teams-server.toml");}
}
