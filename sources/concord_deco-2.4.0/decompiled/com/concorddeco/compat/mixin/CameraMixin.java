package com.concorddeco.compat.mixin;

import com.concorddeco.client.sight.SightView;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Shadow
   private Vec3 position;

   @Shadow
   protected abstract void setPosition(Vec3 var1);

   @Inject(method = "setup", at = @At("TAIL"))
   private void concordDeco$lookFromSight(
      BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo callback
   ) {
      Vec3 eye = SightView.eyePosition(this.position, partialTick);
      if (eye != this.position) {
         this.setPosition(eye);
      }
   }
}
