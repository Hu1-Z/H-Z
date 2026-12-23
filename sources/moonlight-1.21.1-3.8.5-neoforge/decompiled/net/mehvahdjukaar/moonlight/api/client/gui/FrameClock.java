package net.mehvahdjukaar.moonlight.api.client.gui;

import net.minecraft.Util;

public final class FrameClock {
   private long lastMs = -1L;

   public float advance() {
      long now = Util.getMillis();
      float dt = this.lastMs < 0L ? 0.0F : Math.min((float)(now - this.lastMs) / 1000.0F, 0.1F);
      this.lastMs = now;
      return dt;
   }
}
