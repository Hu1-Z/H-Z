package net.mehvahdjukaar.supplementaries.common.entities.goals;

import com.google.common.collect.ImmutableMap;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.raid.Raider;

public class UseCannonBoatBehavior extends Behavior<LivingEntity> {
   private int attackDelay;
   private CannonBlockTile cannon;

   public UseCannonBoatBehavior() {
      super(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_PRESENT, MemoryModuleType.LAST_WOKEN, MemoryStatus.REGISTERED));
   }

   private static LivingEntity getAttackTarget(LivingEntity shooter) {
      return (LivingEntity)shooter.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElseThrow();
   }

   protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
      if (owner.getControlledVehicle() instanceof CannonBoatEntity cb) {
         return cb.getInternalCannon().hasSomeFuelAndProjectiles();
      } else {
         LivingEntity livingentity = getAttackTarget(owner);
         return BehaviorUtils.canSee(owner, livingentity);
      }
   }

   protected boolean canStillUse(ServerLevel level, LivingEntity owner, long gameTime) {
      return owner.getControlledVehicle() instanceof CannonBoatEntity cb ? cb.getInternalCannon().hasSomeFuelAndProjectiles() : false;
   }

   protected void start(ServerLevel level, LivingEntity owner, long gameTime) {
      if (owner.getControlledVehicle() instanceof CannonBoatEntity cb) {
         this.cannon = cb.getInternalCannon();
      }
   }

   protected boolean timedOut(long gameTime) {
      return false;
   }

   protected void stop(ServerLevel level, LivingEntity entity, long gameTime) {
      this.cannon = null;
   }

   protected void tick(ServerLevel level, LivingEntity owner, long gameTime) {
      LivingEntity livingentity = getAttackTarget(owner);
      this.lookAtTarget(owner, livingentity);
      if (this.attackDelay > 0) {
         this.attackDelay--;
      }

      if (PlundererAICommon.aimCannonAndShoot(this.cannon, (Raider)owner, livingentity, this.attackDelay <= 0)) {
         this.attackDelay = Mth.randomBetweenInclusive(level.random, 50, 80);
      }
   }

   private void lookAtTarget(LivingEntity shooter, LivingEntity target) {
      shooter.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
   }
}
