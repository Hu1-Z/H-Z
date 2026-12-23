package top.cnpcplus.mixin;

import bin.cnpcplus.spawner.SpawnDelayStore;
import java.util.TreeSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity.RemovalReason;
import noppes.npcs.controllers.data.CloneSpawnData;
import noppes.npcs.roles.JobSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = JobSpawner.class, remap = false)
public class MixinJobSpawnerAllDynamic {
   @Shadow(remap = false)
   private int number;
   @Unique
   private boolean cnpcplus$batchSpawned;

   @Inject(method = "aiUpdateTask", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$spawnAllConfigured(CallbackInfo ci) {
      JobSpawner self = (JobSpawner)this;
      if (self.npc != null && !self.npc.level().isClientSide) {
         if (self.spawnType == 1 && self.spawned.isEmpty()) {
            if (self.npc.level().getGameTime() >= SpawnDelayStore.getNextTime(self)) {
               TreeSet<Integer> keys = new TreeSet<>(self.data.keySet());
               if (!keys.isEmpty()) {
                  if (this.cnpcplus$batchSpawned && !self.doesntDie) {
                     self.npc.remove(RemovalReason.KILLED);
                     ci.cancel();
                  } else {
                     this.number = keys.last() + 1;

                     for (int key : keys) {
                        CloneSpawnData sd = (CloneSpawnData)self.data.get(key);
                        if (sd != null) {
                           CompoundTag compound = sd.getCompound();
                           if (compound != null && compound.contains("id")) {
                              ((JobSpawnerInvoker)this).cnpcplus$spawnEntity(compound);
                           }
                        }
                     }

                     this.cnpcplus$batchSpawned = !self.spawned.isEmpty();
                     ci.cancel();
                  }
               }
            }
         }
      }
   }

   @Inject(method = "aiShouldExecute", at = @At("RETURN"))
   private void cnpcplus$deathGateWhenIdle(CallbackInfoReturnable<Boolean> cir) {
      JobSpawner self = (JobSpawner)this;
      if (this.cnpcplus$batchSpawned && self.spawnType == 1 && !self.doesntDie) {
         if (self.spawned.isEmpty() && !self.data.isEmpty()) {
            if (self.npc != null && !self.npc.level().isClientSide) {
               if (self.npc.level().getGameTime() >= SpawnDelayStore.getNextTime(self)) {
                  if (!self.npc.isKilled() && self.npc.isAlive()) {
                     self.npc.remove(RemovalReason.KILLED);
                  }
               }
            }
         }
      }
   }

   @Inject(method = "killed", at = @At("HEAD"))
   private void cnpcplus$clearBatchSpawned(CallbackInfo ci) {
      this.cnpcplus$batchSpawned = false;
   }
}
