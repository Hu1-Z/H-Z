package top.cnpcplus.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity.RemovalReason;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.ai.DamageInspectionController;
import top.cnpcplus.ai.NpcAiOptimizerAccess;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCDamageInspection {
   @Inject(method = "updateTasks", at = @At("RETURN"), remap = false)
   private void cnpcplus$installInspectionGoal(CallbackInfo ci) {
      DamageInspectionController.install((EntityNPCInterface)this);
   }

   @Inject(method = "actuallyHurt", at = @At("HEAD"), remap = false)
   private void cnpcplus$inspectUnseenDamage(DamageSource source, float amount, CallbackInfo ci) {
      DamageInspectionController.onHurt((EntityNPCInterface)this, source, amount);
   }

   @Inject(method = "remove", at = @At("HEAD"), remap = false)
   private void cnpcplus$removeInspectionGoal(RemovalReason reason, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (reason == RemovalReason.DISCARDED || reason == RemovalReason.UNLOADED_TO_CHUNK || reason == RemovalReason.UNLOADED_WITH_PLAYER) {
         DamageInspectionController.remove(npc);
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("RETURN"), remap = false)
   private void cnpcplus$ensureInspectionGoalOnLoad(CompoundTag tag, CallbackInfo ci) {
      DamageInspectionController.install((EntityNPCInterface)this);
   }

   @Inject(method = "reset", at = @At("HEAD"), remap = false)
   private void cnpcplus$clearInspectionOnReset(CallbackInfo ci) {
      DamageInspectionController.reset((EntityNPCInterface)this);
   }

   @Inject(method = "onCollide", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$throttleCollisionScan(CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (NpcAiOptimizerAccess.enabled()) {
         if (!NpcAiOptimizerAccess.collideWhenScriptsDisabled() && !NpcAiOptimizerAccess.scriptsEnabled(npc)) {
            ci.cancel();
         } else {
            int interval = NpcAiOptimizerAccess.collideInterval();
            if (interval > 4 && !NpcAiOptimizerAccess.shouldRun(npc, interval)) {
               ci.cancel();
            }
         }
      }
   }
}
