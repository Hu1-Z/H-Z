package net.lionarius.skinrestorer.neoforge.compat.skinshuffle;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

public final class SkinShuffleCompatibility {
   private SkinShuffleCompatibility() {
   }

   public static void initialize() {
      NeoForge.EVENT_BUS.register(SkinShuffleGameEventHandler.class);
      ModContainer mod = (ModContainer)ModList.get().getModContainerById("skinrestorer").get();
      mod.getEventBus().register(SkinShuffleModEventHandler.class);
   }
}
