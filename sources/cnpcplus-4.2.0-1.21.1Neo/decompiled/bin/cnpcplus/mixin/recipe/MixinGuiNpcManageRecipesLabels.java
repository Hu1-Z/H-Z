package bin.cnpcplus.mixin.recipe;

import net.minecraft.network.chat.Component;
import noppes.npcs.client.gui.global.GuiNpcManageRecipes;
import noppes.npcs.containers.ContainerManageRecipes;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiNpcManageRecipes.class)
public class MixinGuiNpcManageRecipesLabels {
   @Shadow(remap = false)
   private ContainerManageRecipes container;

   @Inject(method = "init", at = @At("RETURN"), remap = false)
   private void cnpcplusRelabel(CallbackInfo ci) {
      GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;

      try {
         GuiButtonNop d = self.getButton(5);
         if (d != null) {
            d.setWidth(30);
            d.setMessage(Component.translatable("gui.ignoreDamage"));
         }

         GuiButtonNop n = self.getButton(6);
         if (n != null) {
            n.setWidth(30);
            n.setMessage(Component.translatable("gui.ignoreNBT"));
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(method = "buttonEvent", at = @At("RETURN"), remap = false)
   private void cnpcplus$exclusive(GuiButtonNop button, CallbackInfo ci) {
      if (button != null && (button.id == 5 || button.id == 6)) {
         GuiNpcManageRecipes self = (GuiNpcManageRecipes)this;

         try {
            if (this.container == null || this.container.recipe == null) {
               return;
            }

            if (button.id == 5 && this.container.recipe.ignoreDamage && this.container.recipe.ignoreNBT) {
               this.container.recipe.ignoreNBT = false;
               GuiButtonNop n = self.getButton(6);
               if (n != null) {
                  n.setDisplay(0);
               }
            }
         } catch (Throwable var5) {
         }
      }
   }
}
