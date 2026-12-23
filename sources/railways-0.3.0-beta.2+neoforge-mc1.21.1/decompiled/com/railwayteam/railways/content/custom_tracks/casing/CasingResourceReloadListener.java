package com.railwayteam.railways.content.custom_tracks.casing;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jetbrains.annotations.NotNull;

public class CasingResourceReloadListener implements ResourceManagerReloadListener {
   public static CasingResourceReloadListener INSTANCE = new CasingResourceReloadListener();

   public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
      CasingRenderUtils.clearModelCache();
   }
}
