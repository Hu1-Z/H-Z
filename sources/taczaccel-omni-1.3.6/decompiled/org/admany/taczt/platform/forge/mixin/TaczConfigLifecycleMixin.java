package org.admany.taczt.platform.forge.mixin;

import com.tacz.guns.config.common.AmmoConfig;
import com.tacz.guns.event.LoadingConfigEvent;
import java.util.List;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent.Loading;
import net.minecraftforge.fml.event.config.ModConfigEvent.Reloading;
import org.admany.taczt.platform.forge.raytrace.PassThroughBlockCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LoadingConfigEvent.class, remap = false)
public abstract class TaczConfigLifecycleMixin {
   @Inject(method = "onLoadingConfig", at = @At("TAIL"))
   private static void taczt$loaded(Loading event, CallbackInfo ci) {
      taczt$prepare(event);
   }

   @Inject(method = "onReloadingConfig", at = @At("TAIL"))
   private static void taczt$reloaded(Reloading event, CallbackInfo ci) {
      taczt$prepare(event);
   }

   private static void taczt$prepare(ModConfigEvent event) {
      if ("tacz".equals(event.getConfig().getModId()) && "tacz-common.toml".equals(event.getConfig().getFileName())) {
         PassThroughBlockCache.prepare((List<? extends String>)AmmoConfig.PASS_THROUGH_BLOCKS.get());
      }
   }
}
