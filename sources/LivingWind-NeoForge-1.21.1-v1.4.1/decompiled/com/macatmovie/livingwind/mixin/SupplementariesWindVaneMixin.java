package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.supplementaries.common.block.tiles.WindVaneBlockTile", remap = false)
public abstract class SupplementariesWindVaneMixin {
   @Unique
   private boolean livingwind$suppVaneInitialized;
   @Unique
   private float livingwind$suppVaneYaw;
   @Unique
   private float livingwind$suppVaneVelocity;
   @Unique
   private double livingwind$suppVaneLastFrame = Double.NaN;
   @Unique
   private long livingwind$suppVaneSpecialSpinUntil = Long.MIN_VALUE;

   @Inject(method = "setWindCharged()V", at = @At("TAIL"), remap = false, require = 0)
   private void livingwind$suppVaneCharged(CallbackInfo ci) {
      Level level = ((BlockEntity)this).getLevel();
      if (level != null && level.isClientSide()) {
         this.livingwind$suppVaneSpecialSpinUntil = level.getGameTime() + 40L;
         this.livingwind$suppVaneInitialized = false;
         this.livingwind$suppVaneVelocity = 0.0F;
      }
   }

   @Inject(method = "getYaw(F)F", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
   private void livingwind$steerSupplementariesVane(float partialTicks, CallbackInfoReturnable<Float> cir) {
      if ((Boolean)ClientWindConfig.SUPPLEMENTARIES_WIND_VANE_COMPAT.get() && ClientWindState.hasServerState()) {
         BlockEntity tile = (BlockEntity)this;
         Level level = tile.getLevel();
         if (level != null && level.isClientSide()) {
            if (level.getGameTime() >= this.livingwind$suppVaneSpecialSpinUntil) {
               double frame = (float)level.getGameTime() + Mth.clamp(partialTicks, 0.0F, 1.0F);
               double elapsed = frame - this.livingwind$suppVaneLastFrame;
               if (!this.livingwind$suppVaneInitialized || !Double.isFinite(elapsed) || elapsed < -0.5 || elapsed > 40.0) {
                  this.livingwind$suppVaneYaw = WindMath.normalizeDegrees((Float)cir.getReturnValue());
                  this.livingwind$suppVaneVelocity = 0.0F;
                  this.livingwind$suppVaneLastFrame = frame;
                  this.livingwind$suppVaneInitialized = true;
               }

               float dt = (float)Math.max(0.0, Math.min(2.0, frame - this.livingwind$suppVaneLastFrame));
               this.livingwind$suppVaneLastFrame = frame;
               if (dt > 0.0F) {
                  float strength = Math.max(0.0F, ClientWindState.altitudeStrength() * WindShelter.exposureForStaticAnimation(tile.getBlockPos()));
                  if (strength <= 0.025F) {
                     this.livingwind$suppVaneVelocity = 0.0F;
                  } else {
                     float windScale = Mth.clamp(strength / 2.0F, 0.0F, 1.0F);
                     long seed = tile.getBlockPos().asLong();
                     double phase = ((seed ^ seed >>> 19) & 1023L) * 0.006135923151542565;
                     float amplitude = (0.7F + 2.8F * windScale) * Mth.clamp(strength / 0.22F, 0.0F, 1.0F);
                     float sway = amplitude * (float)(0.68 * Math.sin(frame * 0.038 + phase) + 0.32 * Math.sin(frame * 0.017 + phase * 1.47));
                     float target = WindMath.normalizeDegrees(ClientWindState.directionDegrees() + sway);
                     float omega = 0.105F + 0.052F * windScale;
                     float dampingRatio = 0.9F;
                     float delta = WindMath.shortestDeltaDegrees(this.livingwind$suppVaneYaw, target);
                     float acceleration = omega * omega * delta - 2.0F * dampingRatio * omega * this.livingwind$suppVaneVelocity;
                     this.livingwind$suppVaneVelocity = Mth.clamp(this.livingwind$suppVaneVelocity + acceleration * dt, -7.5F, 7.5F);
                     this.livingwind$suppVaneYaw = WindMath.normalizeDegrees(this.livingwind$suppVaneYaw + this.livingwind$suppVaneVelocity * dt);
                  }
               }

               cir.setReturnValue(this.livingwind$suppVaneYaw);
            }
         }
      } else {
         this.livingwind$suppVaneInitialized = false;
         this.livingwind$suppVaneVelocity = 0.0F;
         this.livingwind$suppVaneLastFrame = Double.NaN;
      }
   }
}
