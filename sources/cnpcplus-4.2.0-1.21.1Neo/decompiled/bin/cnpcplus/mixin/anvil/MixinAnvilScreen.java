package bin.cnpcplus.mixin.anvil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AnvilScreen.class, remap = false)
public class MixinAnvilScreen {
   @Unique
   private static final int CNPCPLUS_GUI_WIDTH = 176;

   @ModifyConstant(method = "renderLabels", constant = @Constant(intValue = 40), require = 1, remap = false)
   private int cnpcplus$skipTooExpensive(int original) {
      return Integer.MAX_VALUE;
   }

   @Inject(method = "renderLabels", at = @At("TAIL"), require = 1, remap = false)
   private void cnpcplus$drawNegativeCost(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
      AnvilScreen self = (AnvilScreen)this;
      AnvilMenu menu = (AnvilMenu)self.getMenu();
      int cost = menu.getCost();
      if (cost < 0) {
         if (menu.getSlot(2).hasItem()) {
            Font font = Minecraft.getInstance().font;
            Component text = Component.translatable("cnpcplus.anvil.give", new Object[]{-cost});
            int x = 168 - font.width(text) - 2;
            graphics.fill(x - 2, 67, 168, 79, 1325400064);
            graphics.drawString(font, text, x, 69, 8453920);
         }
      }
   }
}
