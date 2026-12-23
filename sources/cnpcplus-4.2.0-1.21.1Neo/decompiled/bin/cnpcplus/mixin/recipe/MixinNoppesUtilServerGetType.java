package bin.cnpcplus.mixin.recipe;

import net.minecraft.world.inventory.MenuType;
import noppes.npcs.CustomContainer;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.constants.EnumGuiType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoppesUtilServer.class)
public class MixinNoppesUtilServerGetType {
   @Inject(method = "getType", at = @At("HEAD"), cancellable = true, remap = false)
   private static void cnpcplus$getType(EnumGuiType gui, CallbackInfoReturnable<MenuType<?>> cir) {
      if (gui == EnumGuiType.ManageRecipes) {
         cir.setReturnValue(CustomContainer.container_managerecipes);
      }
   }
}
