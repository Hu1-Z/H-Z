package com.moulberry.axiom.utils;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

public record BoundFramebufferBackup(int readFbo, int drawFbo) {
   public static BoundFramebufferBackup create() {
      if (RenderHelper.isOpenGl()) {
         int oldReadFbo = GL11.glGetInteger(36010);
         int oldDrawFbo = GL11.glGetInteger(36006);
         return new BoundFramebufferBackup(oldReadFbo, oldDrawFbo);
      } else {
         return new BoundFramebufferBackup(0, 0);
      }
   }

   public void restore() {
      if (RenderHelper.isOpenGl()) {
         GlStateManager._glBindFramebuffer(36008, this.readFbo);
         GlStateManager._glBindFramebuffer(36009, this.drawFbo);
      }
   }
}
