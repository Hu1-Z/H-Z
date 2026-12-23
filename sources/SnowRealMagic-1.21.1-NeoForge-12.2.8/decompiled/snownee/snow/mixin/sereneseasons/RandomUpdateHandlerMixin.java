package snownee.snow.mixin.sereneseasons;

import glitchcore.event.TickEvent.Level;
import glitchcore.event.TickEvent.Phase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.api.season.Season.SubSeason;
import sereneseasons.season.RandomUpdateHandler;
import snownee.snow.SnowCommonConfig;

@Mixin(value = RandomUpdateHandler.class, remap = false)
public abstract class RandomUpdateHandlerMixin {
   @Inject(at = @At("HEAD"), method = "onWorldTick", cancellable = true)
   private static void srm_onWorldTick(Level event, CallbackInfo ci) {
      if (!SnowCommonConfig.forceVanillaIceSnowLogic) {
         net.minecraft.world.level.Level level = event.getLevel();
         if (event.getPhase() == Phase.END && !level.isClientSide()) {
            SubSeason subSeason = SeasonHelper.getSeasonState(level).getSubSeason();
            adjustWeatherFrequency(level, subSeason);
         }

         ci.cancel();
      }
   }

   @Shadow
   private static void adjustWeatherFrequency(net.minecraft.world.level.Level world, SubSeason subSeason) {
      throw new AssertionError();
   }
}
