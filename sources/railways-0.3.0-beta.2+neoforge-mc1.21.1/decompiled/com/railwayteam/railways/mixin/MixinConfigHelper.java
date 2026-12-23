package com.railwayteam.railways.mixin;

import com.railwayteam.railways.config.CRConfigs;
import net.createmod.catnip.config.ui.ConfigHelper;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ConfigHelper.class, remap = false)
public class MixinConfigHelper {
   @Inject(method = "hasAnyForgeConfig", at = @At("HEAD"), cancellable = true)
   private static void markSNRConfig(String modID, CallbackInfoReturnable<Boolean> cir) {
      if (modID.equals("railways")) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "findForgeConfigSpecFor", at = @At("HEAD"), cancellable = true)
   private static void returnSNRConfig(Type type, String modID, CallbackInfoReturnable<IConfigSpec> cir) {
      if (modID.equals("railways")) {
         cir.setReturnValue(CRConfigs.byType(type).specification);
      }
   }
}
