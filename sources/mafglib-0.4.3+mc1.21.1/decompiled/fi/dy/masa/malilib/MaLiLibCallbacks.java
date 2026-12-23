package fi.dy.masa.malilib;

import fi.dy.masa.malilib.config.IConfigBoolean;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;

public class MaLiLibCallbacks {
   public static void init() {
      MaLiLibConfigs.Generic.RENDER_TRANSPARENCY_FIX.setValueChangeCallback(MaLiLibCallbacks::RenderFixCallback);
   }

   public static void RenderFixCallback(IConfigBoolean config) {
      if (config.getBooleanValue()) {
         Minecraft.getInstance().options.graphicsMode().set(GraphicsStatus.FANCY);
         Minecraft.getInstance().levelRenderer.allChanged();
      }
   }
}
