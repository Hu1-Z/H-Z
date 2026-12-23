package noppes.npcs.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import noppes.npcs.client.gui.GuiMerchantAdd;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiBasicContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
   @Redirect(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
   )
   public void renderBackgroundProxy(Screen instance, GuiGraphics p_283688_, int p_299421_, int p_298679_, float p_297268_) {
      if (!(instance instanceof GuiCustom)
         && !(instance instanceof GuiBasicContainer)
         && !(instance instanceof GuiMerchantAdd)
         && !(instance instanceof GuiBasic)) {
         instance.renderBackground(p_283688_, p_299421_, p_298679_, p_297268_);
      }
   }
}
