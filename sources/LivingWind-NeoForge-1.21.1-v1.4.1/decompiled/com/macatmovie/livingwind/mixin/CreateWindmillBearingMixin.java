package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.compat.CreateWindmillScaling;
import com.macatmovie.livingwind.config.WindConfig;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity", remap = false)
public abstract class CreateWindmillBearingMixin {
   @Unique
   private static boolean livingwind$inspectionWarned;
   @Shadow(remap = false)
   protected float lastGeneratedSpeed;
   @Unique
   private boolean livingwind$bypassWindMultiplier;
   @Unique
   private float livingwind$appliedRpm;
   @Unique
   private long livingwind$lastCheck = Long.MIN_VALUE;

   @Shadow(remap = false)
   public abstract float getGeneratedSpeed();

   @Shadow(remap = false)
   public abstract void updateGeneratedRotation();

   @Inject(method = "getGeneratedSpeed()F", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
   private void livingwind$windDrivenSpeed(CallbackInfoReturnable<Float> cir) {
      if (!this.livingwind$bypassWindMultiplier && (Boolean)WindConfig.CREATE_WINDMILLS_ENABLED.get()) {
         float raw = (Float)cir.getReturnValue();
         BlockEntity blockEntity = (BlockEntity)this;
         Level level = blockEntity.getLevel();
         if (Math.abs(raw) < 1.0E-4F) {
            if (level != null && !level.isClientSide()) {
               this.livingwind$appliedRpm = 0.0F;
            }
         } else if (level != null) {
            if (level.isClientSide()) {
               if (Math.abs(this.lastGeneratedSpeed) > 1.0E-4F) {
                  cir.setReturnValue(this.lastGeneratedSpeed);
               }
            } else {
               if (this.livingwind$appliedRpm > 0.0F) {
                  cir.setReturnValue(Math.copySign(this.livingwind$appliedRpm, raw));
               }
            }
         }
      }
   }

   @Inject(method = "tick()V", at = @At("RETURN"), remap = false, require = 1)
   private void livingwind$refreshWindmill(CallbackInfo ci) {
      BlockEntity tile = (BlockEntity)this;
      if (tile.getLevel() instanceof ServerLevel server) {
         long var16 = server.getGameTime();
         int interval = Math.max(20, (Integer)WindConfig.CREATE_WINDMILL_UPDATE_TICKS.get());
         BlockPos pos = tile.getBlockPos();
         if (Math.floorMod(var16 + pos.asLong(), interval) == 0 && this.livingwind$lastCheck != var16) {
            this.livingwind$lastCheck = var16;
            if (!(Boolean)WindConfig.CREATE_WINDMILLS_ENABLED.get()) {
               if (this.livingwind$appliedRpm != 0.0F) {
                  this.livingwind$appliedRpm = 0.0F;
                  this.updateGeneratedRotation();
               }
            } else if (!this.livingwind$hasAssembledContraption()) {
               this.livingwind$appliedRpm = 0.0F;
            } else {
               this.livingwind$bypassWindMultiplier = true;

               float vanilla;
               try {
                  vanilla = this.getGeneratedSpeed();
               } finally {
                  this.livingwind$bypassWindMultiplier = false;
               }

               float magnitude = Math.abs(vanilla);
               if (magnitude < 1.0E-4F) {
                  this.livingwind$appliedRpm = 0.0F;
               } else {
                  float wind = WindApi.getAt(server, pos).strength();
                  float wanted = CreateWindmillScaling.targetRpm(
                     magnitude,
                     wind,
                     ((Double)WindConfig.CREATE_WINDMILL_MIN_MULTIPLIER.get()).floatValue(),
                     ((Double)WindConfig.CREATE_WINDMILL_MAX_MULTIPLIER.get()).floatValue(),
                     ((Double)WindConfig.CREATE_WINDMILL_RPM_STEP.get()).floatValue()
                  );
                  float current = this.livingwind$appliedRpm > 0.0F ? this.livingwind$appliedRpm : magnitude;
                  float next = CreateWindmillScaling.approachRpm(
                     current,
                     wanted,
                     ((Double)WindConfig.CREATE_WINDMILL_MAX_CHANGE_PER_UPDATE.get()).floatValue(),
                     ((Double)WindConfig.CREATE_WINDMILL_MIN_RPM_CHANGE.get()).floatValue()
                  );
                  if (!(Math.abs(next - current) < 0.001F)) {
                     this.livingwind$appliedRpm = next;
                     this.updateGeneratedRotation();
                  }
               }
            }
         }
      }
   }

   @Unique
   private boolean livingwind$hasAssembledContraption() {
      try {
         Method getContraption = this.getClass().getMethod("getMovedContraption");
         return getContraption.invoke(this) != null;
      } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
         if (!livingwind$inspectionWarned) {
            livingwind$inspectionWarned = true;
            LoggerFactory.getLogger("Living Wind / Create").warn("Could not inspect Create windmill assembly; wind integration skipped", e);
         }

         return false;
      }
   }
}
