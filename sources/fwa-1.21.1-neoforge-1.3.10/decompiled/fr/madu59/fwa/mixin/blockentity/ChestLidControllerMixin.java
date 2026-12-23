package fr.madu59.fwa.mixin.blockentity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.utils.Curves;
import net.minecraft.world.level.block.entity.ChestLidController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChestLidController.class)
public abstract class ChestLidControllerMixin {
   @Shadow
   private boolean shouldBeOpen;

   @ModifyReturnValue(at = @At("RETURN"), method = "getOpenness")
   private float fwa$getOpenness(float original) {
      return SettingsManager.MOD_TOGGLE.getValue()
         ? 1.0F - (float)Math.cbrt(1.0F - (float)Curves.ease(original, SettingsManager.CHEST_EASING.getValue(), this.shouldBeOpen))
         : original;
   }
}
