package org.admany.taczt.platform.fabric.v21.mixin;

import com.tacz.guns.config.common.AmmoConfig;
import com.tacz.guns.event.LoadingConfigEvent;
import java.util.List;
import org.admany.taczt.platform.fabric.v21.raytrace.PassThroughBlockCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LoadingConfigEvent.class, remap = false)
public abstract class TaczConfigLifecycleMixin {
   @Inject(method = {"onLoadingConfig", "onReloadingConfig"}, at = @At("TAIL"))
   private static void taczt$prepare(@Coerce Object event, CallbackInfo ci) {
      try {
         Object config;
         try {
            config = event.getClass().getMethod("getConfig").invoke(event);
         } catch (NoSuchMethodException ignored) {
            config = event;
         }

         if ("tacz".equals(config.getClass().getMethod("getModId").invoke(config))
            && "COMMON".equals(config.getClass().getMethod("getType").invoke(config).toString())) {
            PassThroughBlockCache.prepare((List<? extends String>)AmmoConfig.PASS_THROUGH_BLOCKS.get());
         }
      } catch (ReflectiveOperationException failure) {
         throw new IllegalStateException("Cannot refresh TaCZ block configuration", failure);
      }
   }
}
