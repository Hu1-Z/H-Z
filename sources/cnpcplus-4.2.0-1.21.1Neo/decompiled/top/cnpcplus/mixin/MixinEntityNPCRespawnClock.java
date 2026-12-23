package top.cnpcplus.mixin;

import bin.cnpcplus.config.CnpcPlusConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity.RemovalReason;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.respawn.RespawnClock;
import top.cnpcplus.respawn.RespawnTimer;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCRespawnClock {
   @Unique
   private RespawnTimer cnpcplus$respawnTimer;

   @Unique
   private boolean cnpcplus$clockEnabled() {
      return (Boolean)CnpcPlusConfig.NPC_RESPAWN_GAME_CLOCK.get();
   }

   @Unique
   private RespawnTimer cnpcplus$timer(EntityNPCInterface npc, RespawnClock clock, long wall) {
      boolean enabled = this.cnpcplus$clockEnabled();
      if (this.cnpcplus$respawnTimer == null) {
         long remaining = npc.killedtime > 0L ? RespawnTimer.remaining(npc.killedtime, wall) : Math.max(0L, npc.stats.respawnTime) * 1000L;
         this.cnpcplus$respawnTimer = RespawnTimer.start(npc.getUUID(), clock, remaining, enabled, wall);
      }

      this.cnpcplus$respawnTimer = this.cnpcplus$respawnTimer.rebind(npc.getUUID(), clock, enabled, wall);
      if (!enabled) {
         npc.killedtime = this.cnpcplus$respawnTimer.wallDeadline();
      }

      return this.cnpcplus$respawnTimer;
   }

   @Inject(method = "remove", at = @At(value = "INVOKE", target = "Lnoppes/npcs/roles/RoleInterface;killed()V"), require = 1)
   private void cnpcplus$recordDeath(RemovalReason reason, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (npc.level() instanceof ServerLevel level) {
         RespawnClock clock = RespawnClock.get(level);
         long wall = System.currentTimeMillis();
         if (this.cnpcplus$respawnTimer == null) {
            this.cnpcplus$respawnTimer = RespawnTimer.start(
               npc.getUUID(), clock, Math.max(0L, npc.stats.respawnTime) * 1000L, this.cnpcplus$clockEnabled(), wall
            );
         }

         this.cnpcplus$timer(npc, clock, wall);
      }
   }

   @Inject(method = "tickDeath", at = @At("HEAD"), require = 1)
   private void cnpcplus$convertBeforeNativeRead(CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (npc.level() instanceof ServerLevel level && npc.stats.spawnCycle != 3 && npc.stats.spawnCycle != 4) {
         this.cnpcplus$timer(npc, RespawnClock.get(level), System.currentTimeMillis());
      }
   }

   @Redirect(method = "tickDeath", at = @At(value = "INVOKE", target = "Ljava/lang/System;currentTimeMillis()J"), require = 1)
   private long cnpcplus$compareGameDeadline() {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      long wall = System.currentTimeMillis();
      if (npc.level() instanceof ServerLevel level) {
         RespawnClock var7 = RespawnClock.get(level);
         RespawnTimer timer = this.cnpcplus$timer(npc, var7, wall);
         if (!this.cnpcplus$clockEnabled()) {
            return wall;
         } else {
            return timer.ready(var7.now()) ? Long.MAX_VALUE : Long.MIN_VALUE;
         }
      } else {
         return wall;
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("RETURN"), require = 1)
   private void cnpcplus$loadDeadline(CompoundTag tag, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      this.cnpcplus$respawnTimer = null;
      if (npc.level() instanceof ServerLevel level
         && npc.stats.spawnCycle != 3
         && npc.stats.spawnCycle != 4
         && (npc.killedtime > 0L || npc.getHealth() <= 0.0F)) {
         long wall = System.currentTimeMillis();
         RespawnClock clock = RespawnClock.get(level);
         this.cnpcplus$respawnTimer = RespawnTimer.read(tag, npc.getUUID(), clock, this.cnpcplus$clockEnabled(), wall);
         this.cnpcplus$timer(npc, clock, wall);
      }
   }

   @Inject(method = "addAdditionalSaveData", at = @At("RETURN"), require = 1)
   private void cnpcplus$saveDeadline(CompoundTag tag, CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (!(
         npc.level() instanceof ServerLevel level && npc.stats.spawnCycle != 3 && npc.stats.spawnCycle != 4 && (npc.killedtime > 0L || npc.getHealth() <= 0.0F)
      )) {
         tag.remove("CNPCPlusRespawn");
      } else {
         RespawnClock clock = RespawnClock.get(level);
         this.cnpcplus$timer(npc, clock, System.currentTimeMillis()).write(tag, clock.now());
         tag.putLong("KilledTime", npc.killedtime);
      }
   }

   @Inject(method = "reset", at = @At("HEAD"), require = 1)
   private void cnpcplus$clearDeadline(CallbackInfo ci) {
      this.cnpcplus$respawnTimer = null;
   }
}
