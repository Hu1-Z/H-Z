package top.cnpcplus.mixin;

import bin.cnpcplus.config.CnpcPlusConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import noppes.npcs.ai.EntityAIReturn;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.ai.NpcControlAccess;
import top.cnpcplus.ai.PursuitLimit;
import top.cnpcplus.ai.ReturnHomeState;
import top.cnpcplus.config.ServerConfigAccess;

@Mixin(value = EntityAIReturn.class, remap = false)
public abstract class MixinEntityAIReturnSmoothArrival {
   @Shadow
   @Final
   private EntityNPCInterface npc;
   @Shadow
   private double endPosX;
   @Shadow
   private double endPosY;
   @Shadow
   private double endPosZ;
   @Shadow
   private int totalTicks;
   @Shadow
   private int stuckTicks;
   @Shadow
   private int stuckCount;
   @Shadow
   private boolean wasAttacked;
   @Unique
   private boolean cnpcplus$retryNearHome;

   @Inject(method = {"canUse", "canContinueToUse"}, at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$skipControlledMount(CallbackInfoReturnable<Boolean> cir) {
      if (this.npc.isVehicle() && this.npc.ais.mountControl) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "navigate", at = @At("RETURN"), require = 1)
   private void cnpcplus$trackReturnDestination(boolean towards, CallbackInfo ci) {
      if (((NpcControlAccess)this.npc).cnpcplus$isForcedReturning() || ServerConfigAccess.bool(CnpcPlusConfig.RETURN_START_SMOOTH_ARRIVAL, true)) {
         ReturnHomeState.start(this.npc, new Vec3(this.endPosX, this.endPosY, this.endPosZ));
      }
   }

   @Inject(method = "navigate", at = @At("HEAD"), require = 1)
   private void cnpcplus$returnToSpawn(boolean towards, CallbackInfo ci) {
      if (((NpcControlAccess)this.npc).cnpcplus$isForcedReturning()) {
         this.wasAttacked = false;
      }
   }

   @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$startForcedReturn(CallbackInfoReturnable<Boolean> cir) {
      if (((NpcControlAccess)this.npc).cnpcplus$isForcedReturning()) {
         cir.setReturnValue(
            this.npc.getTarget() == null
               && !this.npc.isKilled()
               && !this.npc.isPassenger()
               && !this.npc.isInteracting()
               && (!this.npc.isVehicle() || !this.npc.ais.mountControl)
               && !ReturnHomeState.arrived(this.npc, PursuitLimit.home(this.npc))
         );
      }
   }

   @Redirect(method = "navigate", at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityNPCInterface;getStartYPos()D"), require = 1)
   private double cnpcplus$returnToGroundSurface(EntityNPCInterface npc) {
      double y = npc.getStartYPos();
      if ((((NpcControlAccess)npc).cnpcplus$isForcedReturning() || ServerConfigAccess.bool(CnpcPlusConfig.RETURN_START_SMOOTH_ARRIVAL, true))
         && npc.getNavigation() instanceof GroundPathNavigation) {
         for (BlockPos pos = BlockPos.containing(npc.getStartXPos(), y, npc.getStartZPos()); pos.getY() > npc.level().getMinBuildHeight(); pos = pos.below()) {
            VoxelShape shape = npc.level().getBlockState(pos).getCollisionShape(npc.level(), pos);
            if (!shape.isEmpty()) {
               return pos.getY() + shape.max(Axis.Y);
            }
         }

         return y;
      } else {
         return y;
      }
   }

   @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$continueToActualDestination(CallbackInfoReturnable<Boolean> cir) {
      Vec3 target = ReturnHomeState.target(this.npc);
      if (target != null) {
         if (((NpcControlAccess)this.npc).cnpcplus$isForcedReturning()) {
            cir.setReturnValue(
               this.npc.getTarget() == null
                  && !this.npc.isKilled()
                  && !this.npc.isPassenger()
                  && !this.npc.isInteracting()
                  && (!this.npc.isVehicle() || !this.npc.ais.mountControl)
                  && !ReturnHomeState.arrived(this.npc, target)
                  && this.totalTicks <= this.cnpcplus$configurableTimeout(600)
            );
         } else {
            cir.setReturnValue(
               !this.npc.isFollower()
                  && !this.npc.isKilled()
                  && !this.npc.isAttacking()
                  && !this.npc.isInteracting()
                  && !this.npc.isPassenger()
                  && this.npc.ais.shouldReturnHome()
                  && (!this.npc.isVehicle() || !this.npc.ais.mountControl)
                  && !ReturnHomeState.arrived(this.npc, target)
                  && this.totalTicks <= this.cnpcplus$configurableTimeout(600)
            );
         }
      }
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;isDone()Z"), require = 1)
   private boolean cnpcplus$letFinalControllerFinish(PathNavigation navigation) {
      return navigation.isDone() && ReturnHomeState.finalApproach(this.npc) == null;
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityNPCInterface;setPos(DDD)V"), require = 2)
   private void cnpcplus$deferEarlyTeleportNearHome(EntityNPCInterface npc, double x, double y, double z) {
      double tolerance = ServerConfigAccess.decimal(CnpcPlusConfig.RETURN_START_ARRIVAL_TOLERANCE, 3.0);
      double dx = x - npc.getX();
      double dz = z - npc.getZ();
      this.cnpcplus$retryNearHome = ReturnHomeState.target(npc) != null
         && this.totalTicks <= this.cnpcplus$configurableTimeout(600)
         && dx * dx + dz * dz <= tolerance * tolerance;
      if (!this.cnpcplus$retryNearHome) {
         npc.setPos(x, y, z);
      }
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;stop()V"), require = 2)
   private void cnpcplus$retryNearHome(PathNavigation navigation) {
      navigation.stop();
      if (this.cnpcplus$retryNearHome) {
         this.cnpcplus$retryNearHome = false;
         this.stuckTicks = this.stuckCount = 0;
         navigation.moveTo(this.endPosX, this.endPosY, this.endPosZ, 1.0);
      }
   }

   @ModifyConstant(method = {"tick", "canContinueToUse"}, constant = @Constant(intValue = 600), require = 2)
   private int cnpcplus$configurableTimeout(int original) {
      return ServerConfigAccess.integer(CnpcPlusConfig.RETURN_START_TIMEOUT_SECONDS, 30) * 20;
   }

   @Inject(method = "stop", at = @At("RETURN"), require = 1)
   private void cnpcplus$releaseReturnControl(CallbackInfo ci) {
      Vec3 target = ReturnHomeState.end(this.npc);
      if (target != null && ReturnHomeState.arrived(this.npc, target) && !this.npc.isAttacking() && !this.npc.isInteracting() && !this.npc.isKilled()) {
         this.npc.getMoveControl().setWantedPosition(this.npc.getX(), this.npc.getY(), this.npc.getZ(), 0.0);
         this.npc.setXxa(0.0F);
         this.npc.setZza(0.0F);
         this.npc.setDeltaMovement(0.0, this.npc.getDeltaMovement().y, 0.0);
         if (this.npc.ais.getStandingType() == 1) {
            float yaw = this.npc.ais.orientation;
            this.npc.setYRot(yaw);
            this.npc.setYBodyRot(yaw);
            this.npc.setYHeadRot(yaw);
         }

         this.npc.setCurrentAnimation(this.npc.ais.getAnimation());
         this.npc.refreshDimensions();
         this.npc.updateAI = true;
      }
   }
}
