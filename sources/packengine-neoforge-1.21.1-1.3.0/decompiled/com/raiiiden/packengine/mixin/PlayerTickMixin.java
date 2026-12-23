package com.raiiiden.packengine.mixin;

import com.raiiiden.packengine.platform.PackEngineEvents;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerTickMixin {
   @Inject(method = "tick", at = @At("TAIL"))
   private void packengine$afterTick(CallbackInfo ci) {
      Player self = (Player)this;
      if (!self.level().isClientSide()) {
         PackEngineEvents.serverPlayerTick(self);
      }
   }
}
