package bin.cnpcplus.mixin.spawner;

import bin.cnpcplus.spawner.SpawnDelayStore;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.roles.JobSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = JobSpawner.class, remap = false)
public abstract class MixinJobSpawnerDelay {
   @Shadow
   public List<LivingEntity> spawned;

   @Inject(method = "save", at = @At("RETURN"))
   private void cnpcplus$saveDelay(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
      if (compound != null) {
         compound.putInt("SpawnDelay", SpawnDelayStore.getDelay((JobSpawner)this));
      }
   }

   @Inject(method = "load", at = @At("RETURN"))
   private void cnpcplus$loadDelay(CompoundTag compound, CallbackInfo ci) {
      if (compound != null) {
         SpawnDelayStore.setDelay((JobSpawner)this, compound.getInt("SpawnDelay"));
      }
   }

   @Inject(method = "aiUpdateTask", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$checkCooldown(CallbackInfo ci) {
      JobSpawner self = (JobSpawner)this;
      if (self.npc != null && self.npc.level() != null) {
         if (this.spawned != null && this.spawned.isEmpty()) {
            if (SpawnDelayStore.getDelay(self) > 0) {
               if (self.npc.level().getGameTime() < SpawnDelayStore.getNextTime(self)) {
                  ci.cancel();
               }
            }
         }
      }
   }

   @Inject(method = "checkSpawns", at = @At("RETURN"))
   private void cnpcplus$startCooldown(CallbackInfo ci) {
      JobSpawner self = (JobSpawner)this;
      if (self.npc != null && self.npc.level() != null) {
         if (this.spawned != null && this.spawned.isEmpty()) {
            int delay = SpawnDelayStore.getDelay(self);
            if (delay > 0) {
               SpawnDelayStore.setNextTime(self, self.npc.level().getGameTime() + delay);
            }
         }
      }
   }
}
