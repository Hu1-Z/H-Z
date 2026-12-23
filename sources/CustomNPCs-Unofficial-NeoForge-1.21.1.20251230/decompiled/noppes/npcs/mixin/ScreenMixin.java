package noppes.npcs.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import noppes.npcs.client.gui.GuiMerchantAdd;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiBasicContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
   @Inject(at = @At("TAIL"), method = "init*")
   private void renderToBuffer(Minecraft mc, int width, int height, CallbackInfo callbackInfo) {
      if (this instanceof GuiCustom gui && gui.subgui != null) {
         gui.subgui.init(mc, width, height);
      }
   }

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
