package org.admany.taczt.platform.fabric.v21.client.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

final class FramebufferBindings {
   private FramebufferBindings() {
   }

   static long capture() {
      return (long)GL11.glGetInteger(36010) << 32 | Integer.toUnsignedLong(GL11.glGetInteger(36006));
   }

   static void restore(long bindings) {
      int read = (int)(bindings >>> 32);
      int draw = (int)bindings;
      if (read == draw) {
         GlStateManager._glBindFramebuffer(36160, draw);
      } else {
         GlStateManager._glBindFramebuffer(36008, read);
         GlStateManager._glBindFramebuffer(36009, draw);
      }
   }
}
