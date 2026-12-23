package com.tryken.trydeas_meleez.effect;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class BleedingEffect extends MobEffect {
   public BleedingEffect() {
      super(MobEffectCategory.HARMFUL, 16711680);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      float damagePerTick = 1.0F + amplifier * 0.5F;
      LivingEntity attacker = getStoredAttacker(entity);
      Vec3 velocityBefore = entity.getDeltaMovement();
      entity.hurt(entity.damageSources().magic(), damagePerTick);
      if (entity.isDeadOrDying() && attacker != null) {
         entity.setLastHurtByPlayer(attacker instanceof Player player ? player : null);
         entity.hurtTime = 0;
      }

      entity.setDeltaMovement(velocityBefore);
      entity.hurtMarked = false;
      return true;
   }

   public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
      return duration % 20 == 0;
   }

   public boolean isBeneficial() {
      return false;
   }

   public static void storeAttacker(LivingEntity target, LivingEntity attacker) {
      target.getPersistentData().putUUID("BleedingAttacker", attacker.getUUID());
   }

   private static LivingEntity getStoredAttacker(LivingEntity entity) {
      if (!entity.getPersistentData().hasUUID("BleedingAttacker")) {
         return null;
      }

      UUID attackerUUID = entity.getPersistentData().getUUID("BleedingAttacker");
      return entity.level() instanceof ServerLevel serverLevel && serverLevel.getEntity(attackerUUID) instanceof LivingEntity livingAttacker
         ? livingAttacker
         : null;
   }
}
