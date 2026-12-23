package com.raiiiden.doomsday_decoration.config;

import java.util.List;
import java.util.function.Supplier;

public final class DoomsdayDecorationConfig {
   public static final String FILE_NAME = "doomsday_decoration-common.toml";
   public static final String BLOCK_BREAK_MODE_KEY = "blockBreakMode";
   public static final DoomsdayDecorationConfig.BlockBreakMode BLOCK_BREAK_MODE_DEFAULT = DoomsdayDecorationConfig.BlockBreakMode.DROP_NOTHING;
   public static final List<String> BLOCK_BREAK_MODE_COMMENT = List.of(
      "Controls how Doomsday Decoration blocks behave when players try to break them.",
      "BREAKABLE: normal breaking and normal loot drops.",
      "UNBREAKABLE: players cannot break the blocks.",
      "DROP_NOTHING: blocks can be broken, but their block loot is removed."
   );
   public static Supplier<DoomsdayDecorationConfig.BlockBreakMode> BLOCK_BREAK_MODE = () -> BLOCK_BREAK_MODE_DEFAULT;

   private DoomsdayDecorationConfig() {
   }

   public enum BlockBreakMode {
      BREAKABLE,
      UNBREAKABLE,
      DROP_NOTHING;
   }
}
