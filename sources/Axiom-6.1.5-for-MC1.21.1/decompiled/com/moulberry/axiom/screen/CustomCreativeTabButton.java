package com.moulberry.axiom.screen;

import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4264;
import net.minecraft.class_6382;

public class CustomCreativeTabButton extends class_4264 {
   private static final class_2960 ACTIVE = class_2960.method_60654("axiom:custom_tab_active");
   private static final class_2960 INACTIVE = class_2960.method_60654("axiom:custom_tab_inactive");
   private final Runnable onPress;
   private final class_1799 displayItemStack;

   public CustomCreativeTabButton(int x, int y, int w, int h, class_2561 component, class_1799 displayItemStack, Runnable onPress) {
      super(x, y, w, h, component);
      this.displayItemStack = displayItemStack;
      this.onPress = onPress;
   }

   protected void method_47399(class_6382 narrationElementOutput) {
   }

   public void method_25306() {
      this.onPress.run();
   }

   protected void method_48579(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      class_2960 location = this.field_22763 ? INACTIVE : ACTIVE;
      VersionUtilsClient.genericBlitSprite(
         guiGraphics, Dummy.GUI_TEXTURED, location, this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364()
      );
      guiGraphics.method_51445(this.displayItemStack, this.method_46426() + this.method_25368() / 2 - 8, this.method_46427() + this.method_25364() / 2 - 8);
      if (this.method_49606()) {
         guiGraphics.method_51438(class_310.method_1551().field_1772, this.method_25369(), mouseX, mouseY);
      }
   }
}
