package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.CustomNpcs;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.ai.NpcControlAccess;
import top.cnpcplus.ai.PursuitLimit;
import top.cnpcplus.ai.ReturnHomeState;
import top.cnpcplus.wand.WandFreezeState;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinNpcControl implements NpcControlAccess {
   @Shadow
   @Final
   private static EntityDataAccessor<Boolean> Walking;
   @Unique
   private long cnpcplus$freezeEpoch = -1L;
   @Unique
   private boolean cnpcplus$forcedReturning;
   @Unique
   private long cnpcplus$disengageUntil;

   @Override
   public boolean cnpcplus$isFrozen() {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      return this.cnpcplus$freezeEpoch >= 0L
         && npc.level() instanceof ServerLevel level
         && this.cnpcplus$freezeEpoch == WandFreezeState.get(level.getServer()).epoch();
   }

   @Override
   public void cnpcplus$setFrozen(boolean frozen) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      this.cnpcplus$freezeEpoch = frozen ? WandFreezeState.get(npc.getServer()).epoch() : -1L;
      if (frozen) {
         npc.getNavigation().stop();
         npc.setDeltaMovement(Vec3.ZERO);
         npc.getEntityData().set(Walking, false);
      }
   }

   @Override
   public boolean cnpcplus$isDisengaging() {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      return ((PursuitLimit)npc.advanced).cnpcplus$isPursuitLimited() && npc.level().getGameTime() < this.cnpcplus$disengageUntil;
   }

   @Override
   public boolean cnpcplus$isForcedReturning() {
      return this.cnpcplus$forcedReturning;
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$controlTick(CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (!npc.level().isClientSide) {
         if (this.cnpcplus$isFrozen()) {
            ci.cancel();
         } else if (!CustomNpcs.FreezeNPCs) {
            if (!((PursuitLimit)npc.advanced).cnpcplus$isPursuitLimited()) {
               this.cnpcplus$forcedReturning = false;
               this.cnpcplus$disengageUntil = 0L;
            } else {
               LivingEntity target = npc.getTarget();
               if (target != null && PursuitLimit.outside(npc, target)) {
                  this.cnpcplus$disengageUntil = npc.level().getGameTime() + 60L;
                  this.cnpcplus$forcedReturning = true;
                  npc.combatHandler.reset();
                  if (npc.getTarget() != null) {
                     ((MobPursuitTargetAccess)npc).cnpcplus$setRawTarget(null);
                  }

                  npc.getNavigation().stop();
               } else if (this.cnpcplus$forcedReturning && (target != null || ReturnHomeState.arrived(npc, PursuitLimit.home(npc)))) {
                  this.cnpcplus$forcedReturning = false;
               }
            }
         }
      }
   }

   @Inject(method = "hurt", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$freezeDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
      if (this.cnpcplus$isFrozen()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "addAdditionalSaveData", at = @At("RETURN"), require = 1)
   private void cnpcplus$saveFrozen(CompoundTag tag, CallbackInfo ci) {
      if (this.cnpcplus$isFrozen()) {
         tag.putBoolean("CNPCPlusFrozen", true);
         tag.putLong("CNPCPlusFreezeEpoch", this.cnpcplus$freezeEpoch);
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("RETURN"), require = 1)
   private void cnpcplus$loadFrozen(CompoundTag tag, CallbackInfo ci) {
      this.cnpcplus$freezeEpoch = tag.getBoolean("CNPCPlusFrozen") ? tag.getLong("CNPCPlusFreezeEpoch") : -1L;
      if (this.cnpcplus$isFrozen()) {
         this.cnpcplus$setFrozen(true);
      } else {
         this.cnpcplus$freezeEpoch = -1L;
      }
   }
}
