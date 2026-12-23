package dev.acoustics.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import dev.acoustics.Acoustics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ModernKineticGunScriptAPI.class, remap = false)
abstract class TracerMixin {
   @Shadow
   private ResourceLocation gunId;

   @ModifyVariable(method = "lambda$shootOnce$2", at = @At("STORE"), index = 18)
   private boolean acoustics$tracer(boolean var1, @Local(argsOnly = true, ordinal = 1) boolean var2) {
      return this.gunId != null && (var2 || Acoustics.integral(this.gunId))
         ? var1 && !this.gunId.getNamespace().equals("tacz") && !this.gunId.getNamespace().equals("daffas_arsenal")
         : var1;
   }
}
