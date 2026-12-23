package dev.rilith.swinginglanterns.mixin;

import dev.rilith.swinginglanterns.util.LanternPlayerCollisionControl;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerPoseFitMixin {
   @Inject(method = "canChangeIntoPose", at = @At("HEAD"))
   private void swinginglanterns$beginPoseFit(Pose pose, CallbackInfoReturnable<Boolean> cir) {
      LanternPlayerCollisionControl.beginPoseFit((Player)this);
   }

   @Inject(method = "canChangeIntoPose", at = @At("RETURN"))
   private void swinginglanterns$endPoseFit(Pose pose, CallbackInfoReturnable<Boolean> cir) {
      LanternPlayerCollisionControl.endPoseFit();
   }
}
