package bin.cnpcplus.mixin.recipe;

import net.minecraft.network.chat.Component;
import noppes.npcs.client.gui.mainmenu.GuiNPCGlobalMainMenu;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiNPCGlobalMainMenu.class)
public class MixinGuiNPCGlobalMainMenuRecipes {
   @Inject(method = "init", at = @At("RETURN"), remap = false)
   private void cnpcplusStripBroken(CallbackInfo ci) {
      GuiNPCGlobalMainMenu self = (GuiNPCGlobalMainMenu)this;

      try {
         GuiButtonNop btn = self.getButton(14);
         if (btn != null) {
            btn.setMessage(Component.translatable("global.recipes"));
         }
      } catch (Throwable var4) {
      }
   }
}
