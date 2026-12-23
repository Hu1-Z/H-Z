package top.cnpcplus.mixin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.server.SPacketToolMobSpawner;
import noppes.npcs.roles.JobSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = JobSpawner.class, remap = false)
public abstract class MixinJobSpawnerMounts {
   @Shadow
   private String id;
   @Shadow
   private int number;
   @Unique
   private final List<Entity> cnpcplus$mounts = new ArrayList<>();

   @Shadow
   private void setTarget(LivingEntity entity, LivingEntity target) {
   }

   @Redirect(
      method = "spawnEntity(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/entity/LivingEntity;",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/packets/server/SPacketToolMobSpawner;spawnClone(Lnet/minecraft/nbt/CompoundTag;DDDLnet/minecraft/world/level/Level;)Lnet/minecraft/world/entity/Entity;"
      ),
      require = 1
   )
   private Entity cnpcplus$trackWholeSummon(CompoundTag tag, double x, double y, double z, Level world) {
      Entity root = SPacketToolMobSpawner.spawnClone(tag, x, y, z, world);
      if (root == null) {
         return null;
      }

      List<Entity> members = root.getSelfAndPassengers().toList();
      LivingEntity primary = members.stream().filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast).findFirst().orElse(null);
      if (primary == null) {
         members.forEach(Entity::discard);
         return null;
      }

      JobSpawner self = (JobSpawner)this;
      UUID group = UUID.randomUUID();

      for (Entity member : members) {
         CompoundTag data = member.getPersistentData();
         data.putString("NpcSpawnerId", this.id);
         data.putInt("NpcSpawnerNr", this.number);
         data.putUUID("CNPCPlusSpawnGroup", group);
         if (member instanceof LivingEntity living) {
            if (living != primary) {
               self.spawned.add(living);
               this.setTarget(living, self.npc.getTarget());
            }

            if (living instanceof EntityNPCInterface npc) {
               npc.stats.spawnCycle = 4;
               npc.stats.respawnTime = 0;
               npc.ais.returnToStart = false;
            }
         } else {
            this.cnpcplus$mounts.add(member);
         }
      }

      return primary;
   }

   @Inject(method = "checkSpawns", at = @At("RETURN"), require = 1)
   private void cnpcplus$removeOrphanMounts(CallbackInfo ci) {
      this.cnpcplus$pruneMounts(((JobSpawner)this).spawned);
   }

   @Unique
   private void cnpcplus$pruneMounts(List<LivingEntity> spawned) {
      HashSet<UUID> active = new HashSet<>();

      for (LivingEntity living : spawned) {
         CompoundTag data = living.getPersistentData();
         if (data.hasUUID("CNPCPlusSpawnGroup")) {
            active.add(data.getUUID("CNPCPlusSpawnGroup"));
         }
      }

      this.cnpcplus$mounts.removeIf(mount -> {
         if (mount.isRemoved()) {
            return true;
         }

         if (active.contains(mount.getPersistentData().getUUID("CNPCPlusSpawnGroup"))) {
            return false;
         }

         mount.discard();
         return true;
      });
   }

   @Inject(method = "getNearbySpawned", at = @At("RETURN"), require = 1)
   private void cnpcplus$recoverMounts(CallbackInfoReturnable<List<LivingEntity>> cir) {
      JobSpawner self = (JobSpawner)this;
      this.cnpcplus$mounts.clear();

      for (Entity entity : self.npc.level().getEntitiesOfClass(Entity.class, self.npc.getBoundingBox().inflate(40.0))) {
         CompoundTag data = entity.getPersistentData();
         if (!(entity instanceof LivingEntity) && !entity.isRemoved() && this.id.equals(data.getString("NpcSpawnerId")) && data.hasUUID("CNPCPlusSpawnGroup")) {
            this.cnpcplus$mounts.add(entity);
         }
      }

      this.cnpcplus$pruneMounts((List<LivingEntity>)cir.getReturnValue());
   }

   @Inject(method = "removeAllSpawned", at = @At("RETURN"), require = 1)
   private void cnpcplus$removeMounts(CallbackInfo ci) {
      this.cnpcplus$mounts.forEach(Entity::discard);
      this.cnpcplus$mounts.clear();
   }
}
