package com.raiiiden.doomsday_decoration;

import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModBlockEntities;
import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModBlocks;
import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModItems;
import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModSounds;
import com.raiiiden.doomsday_decoration.init.DoomsdayDecorationModTabs;
import com.raiiiden.doomsday_decoration.registry.ModRegistry;
import java.util.List;

public final class DoomsdayDecorationMod {
   public static final String MODID = "doomsday_decoration";
   public static Platform platform;

   private DoomsdayDecorationMod() {
   }

   public static List<ModRegistry<?>> registries() {
      return List.of(
         DoomsdayDecorationModSounds.REGISTRY,
         DoomsdayDecorationModBlocks.REGISTRY,
         DoomsdayDecorationModBlockEntities.REGISTRY,
         DoomsdayDecorationModItems.REGISTRY,
         DoomsdayDecorationModTabs.REGISTRY
      );
   }
}
