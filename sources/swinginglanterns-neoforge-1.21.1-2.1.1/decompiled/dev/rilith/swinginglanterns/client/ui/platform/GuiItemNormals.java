package dev.rilith.swinginglanterns.client.ui.platform;

import org.joml.Matrix3f;

public final class GuiItemNormals {
   private GuiItemNormals() {
   }

   public static void base(Matrix3f normal) {
      normal.scaling(1.0F, -1.0F, 1.0F);
   }
}
