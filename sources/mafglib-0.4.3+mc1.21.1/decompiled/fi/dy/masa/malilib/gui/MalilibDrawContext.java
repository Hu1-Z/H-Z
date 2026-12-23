package fi.dy.masa.malilib.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;

public class MalilibDrawContext extends GuiGraphics {
   public MalilibDrawContext(Minecraft client, BufferSource vertexConsumers) {
      super(client, vertexConsumers);
   }

   public void flush() {
      this.bufferSource().endBatch();
   }
}
