package com.tacz.guns.resource;

import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.packs.CompositePackResources;
import net.minecraft.server.packs.PackResources;
import org.slf4j.Logger;

public final class OverlayPackResources extends CompositePackResources {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private final AutoCloseable archive;

   public OverlayPackResources(PackResources base, List<PackResources> overlays, @Nullable AutoCloseable archive) {
      super(base, overlays);
      this.archive = archive;
   }

   public void close() {
      if (this.archive != null) {
         try {
            this.archive.close();
         } catch (Exception e) {
            LOGGER.error("Failed to close gun pack archive {}", this.packId(), e);
         }
      } else {
         super.close();
      }
   }
}
