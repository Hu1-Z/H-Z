package bin.cnpcplus.mixin.ai;

import bin.cnpcplus.config.CnpcPlusConfig;
import noppes.npcs.ai.EntityAIReturn;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityAIReturn.class, remap = false)
public abstract class MixinEntityAIReturn {
   @Shadow
   @Final
   private EntityNPCInterface npc;
   @Shadow
   private int stuckTicks;
   @Shadow
   private int totalTicks;
   @Shadow
   private double endPosX;
   @Shadow
   private double endPosY;
   @Shadow
   private double endPosZ;
   @Shadow
   private int stuckCount;
   @Shadow
   private boolean wasAttacked;

   @Shadow
   protected abstract boolean isTooFar();

   @Shadow
   protected abstract void navigate(boolean var1);

   @Unique
   private static int cnpcplus$timeoutTicks() {
      return Math.max(20, (Integer)CnpcPlusConfig.RETURN_START_TIMEOUT_SECONDS.get() * 20);
   }

   @Unique
   private boolean cnpcplus$nearHome() {
      if (this.npc == null) {
         return false;
      }

      if (!(Boolean)CnpcPlusConfig.RETURN_START_SMOOTH_ARRIVAL.get()) {
         return false;
      }

      double tolerance = (Double)CnpcPlusConfig.RETURN_START_ARRIVAL_TOLERANCE.get();
      double dx = this.npc.getX() - this.endPosX;
      double dz = this.npc.getZ() - this.endPosZ;
      return dx * dx + dz * dz <= tolerance * tolerance;
   }

   @Inject(method = "canContinueToUse", at = @At("RETURN"), cancellable = true)
   private void cnpcplus$continueTimeout(CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         if (this.cnpcplus$blockedByRider()) {
            cir.setReturnValue(false);
         } else if ((Boolean)CnpcPlusConfig.RETURN_START_SMOOTH_ARRIVAL.get()) {
            if (this.totalTicks > cnpcplus$timeoutTicks()) {
               cir.setReturnValue(false);
            }
         }
      }
   }

   @Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
   private void cnpcplus$noReturnWhileRidden(CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)cir.getReturnValue()) {
         if (this.cnpcplus$blockedByRider()) {
            cir.setReturnValue(false);
         }
      }
   }

   @Unique
   private boolean cnpcplus$blockedByRider() {
      if (this.npc == null) {
         return false;
      } else {
         return !this.npc.isVehicle() ? false : this.npc.ais != null && this.npc.ais.mountControl;
      }
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$smoothReturn(CallbackInfo ci) {
      if (this.npc != null) {
         if ((Boolean)CnpcPlusConfig.RETURN_START_SMOOTH_ARRIVAL.get()) {
            this.totalTicks++;
            if (this.totalTicks > cnpcplus$timeoutTicks()) {
               if (!this.cnpcplus$nearHome()) {
                  this.npc.setPos(this.endPosX, this.endPosY, this.endPosZ);
               }

               this.npc.getNavigation().stop();
               ci.cancel();
            } else if (this.stuckTicks > 0) {
               this.stuckTicks--;
               ci.cancel();
            } else if (!this.npc.getNavigation().isDone()) {
               this.stuckCount = 0;
               ci.cancel();
            } else if (this.cnpcplus$nearHome()) {
               this.stuckCount = 0;
               this.stuckTicks = 0;
               this.npc.getNavigation().moveTo(this.endPosX, this.npc.getY(), this.endPosZ, 1.0);
               ci.cancel();
            } else {
               this.stuckCount++;
               this.stuckTicks = 10;
               if (this.totalTicks > 30 && this.wasAttacked && this.isTooFar()) {
                  this.npc.setPos(this.endPosX, this.endPosY, this.endPosZ);
                  this.npc.getNavigation().stop();
               } else {
                  this.navigate(this.stuckCount % 2 == 1);
               }

               ci.cancel();
            }
         }
      }
   }
}
