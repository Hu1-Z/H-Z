package org.cnpccombat.logic;

import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes.Sound;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.neoforge.common.ItemAbilities;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.cnpccombat.api.NpcCombatState;
import org.cnpccombat.mixin.LivingUseItemAccessor;
import org.cnpccombat.network.CnpcNetwork;
import org.jetbrains.annotations.Nullable;

public final class NpcCombatLogic {
   private static final int COMBO_RESET_TICKS = 40;
   private static final int MIN_BLOCKING_RAISE_TICKS = 5;
   private static final ResourceLocation GECKO_CUSTOM_MODEL = ResourceLocation.fromNamespaceAndPath("cnpcgeckoaddon", "custommodelentity");

   private NpcCombatLogic() {
   }

   public static boolean isEligible(Mob mob) {
      if (mob.level().isClientSide || !mob.isAlive()) {
         return false;
      } else if (!areAttackAnimationsEnabled(mob) || usesGeckoModel(mob)) {
         return false;
      } else {
         return mob.getMainHandItem().getItem() instanceof ProjectileWeaponItem ? false : NpcAttackSelector.hasCombatWeapon(mob);
      }
   }

   public static void playFallbackMeleeAnimation(Mob mob) {
      if (!mob.level().isClientSide && mob.isAlive() && areAttackAnimationsEnabled(mob) && !usesGeckoModel(mob)) {
         ItemStack stack = mob.getMainHandItem();
         if (!(stack.getItem() instanceof ProjectileWeaponItem)) {
            String animation = stack.isEmpty() ? "bettercombat:one_handed_punch" : "bettercombat:one_handed_slash_horizontal_right";
            CnpcNetwork.sendAttackAnimation(mob, animation, false, false, 12.0F, 0.5F, 0.06F);
         }
      }
   }

   public static boolean beginAttack(Mob mob, Entity intendedTarget) {
      if (!isEligible(mob)) {
         return false;
      }

      NpcCombatState state = (NpcCombatState)mob;
      if (state.cnpc$getPendingAttack() == null && state.cnpc$getAttackCooldown() <= 0) {
         AttackHand hand = NpcAttackSelector.select(mob, state.cnpc$getComboCount());
         if (hand != null && hand.attack() != null && hand.attack().animation() != null && !hand.attack().animation().isBlank()) {
            if (intendedTarget instanceof LivingEntity livingTarget && validTarget(mob, livingTarget)) {
               state.cnpc$setPendingAttack(hand);
               state.cnpc$setIntendedTargetId(intendedTarget.getId());
               state.cnpc$setComboResetTicks(40);
               startPendingAttack(mob, state, hand);
               return true;
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public static void tick(Mob mob) {
      NpcCombatState state = (NpcCombatState)mob;
      if (state.cnpc$getAttackCooldown() > 0) {
         state.cnpc$setAttackCooldown(state.cnpc$getAttackCooldown() - 1);
      }

      if (state.cnpc$getComboResetTicks() > 0) {
         state.cnpc$setComboResetTicks(state.cnpc$getComboResetTicks() - 1);
         if (state.cnpc$getComboResetTicks() == 0 && state.cnpc$getPendingAttack() == null) {
            state.cnpc$setComboCount(0);
         }
      }

      if (areAttackAnimationsEnabled(mob) && !usesGeckoModel(mob)) {
         AttackHand pending = state.cnpc$getPendingAttack();
         if (pending != null) {
            ItemStack current = pending.isOffHand() ? mob.getOffhandItem() : mob.getMainHandItem();
            if (ItemStack.isSameItemSameComponents(current, pending.itemStack()) && !mob.isDeadOrDying()) {
               Entity intended = state.cnpc$getIntendedTargetId() < 0 ? null : mob.level().getEntity(state.cnpc$getIntendedTargetId());
               if (intended instanceof LivingEntity living && living.isAlive()) {
                  mob.getLookControl().setLookAt(living, 30.0F, 30.0F);
               }

               int windup = state.cnpc$getWindupTicks();
               if (windup > 0) {
                  state.cnpc$setWindupTicks(windup - 1);
                  if (windup - 1 > 0) {
                     return;
                  }
               }

               performAttack(mob, pending, intended);
               state.cnpc$setPendingAttack(null);
               state.cnpc$setIntendedTargetId(-1);
               state.cnpc$setComboCount(state.cnpc$getComboCount() + 1);
               state.cnpc$setComboResetTicks(40);
            } else {
               cancelPending(state);
            }
         }
      } else {
         cancelPending(state);
      }
   }

   public static boolean isWithinWeaponRange(Mob mob, LivingEntity target) {
      AttackHand hand = NpcAttackSelector.select(mob, ((NpcCombatState)mob).cnpc$getComboCount());
      return hand != null && isWithinRange(mob, target, hand);
   }

   private static boolean isWithinRange(Mob mob, LivingEntity target, AttackHand hand) {
      double range = NpcCombatMath.attackRange(mob, hand);
      return mob.distanceTo(target) <= range + target.getBbWidth() * 0.5;
   }

   private static void cancelPending(NpcCombatState state) {
      state.cnpc$setPendingAttack(null);
      state.cnpc$setWindupTicks(0);
      state.cnpc$setIntendedTargetId(-1);
   }

   private static void startPendingAttack(Mob mob, NpcCombatState state, AttackHand hand) {
      float length = NpcCombatMath.attackDurationTicks(mob, hand);
      int interval = NpcCombatMath.attackIntervalTicks(mob, hand);
      int impact = NpcCombatMath.impactTick(mob, hand);
      float upswingRate = NpcCombatMath.animationUpswingRate(hand);
      state.cnpc$setAttackCooldown(interval);
      state.cnpc$setWindupTicks(impact);
      CnpcNetwork.sendAttackAnimation(mob, hand.attack().animation(), hand.isOffHand(), hand.attributes().isTwoHanded(), length, upswingRate, upswingRate);
      playSound(mob, hand.attack().swingSound());
   }

   private static void performAttack(Mob mob, AttackHand hand, @Nullable Entity intendedTarget) {
      if (intendedTarget instanceof LivingEntity target
         && validTarget(mob, target)
         && FriendlyFireGuard.canDamage(mob, target)
         && isWithinRange(mob, target, hand)) {
         completeShieldRaiseIfStarted(target);
         if (invokeVanillaAttack(mob, target)) {
            playSound(mob, hand.attack().impactSound());
            NpcSweep.sweep(mob, hand, target);
         }

         mob.setNoActionTime(0);
      }
   }

   private static void completeShieldRaiseIfStarted(LivingEntity target) {
      if (target instanceof Player player && player.isUsingItem()) {
         ItemStack stack = player.getUseItem();
         if (stack.canPerformAction(ItemAbilities.SHIELD_BLOCK)) {
            int duration = stack.getUseDuration(player);
            int elapsed = duration - player.getUseItemRemainingTicks();
            if (elapsed < 5) {
               ((LivingUseItemAccessor)player).cnpccombat$setUseItemRemaining(duration - 5);
            }
         }
      }
   }

   private static boolean validTarget(Mob mob, LivingEntity target) {
      return target != mob && target.isAlive() && !target.isSpectator() && !mob.isAlliedTo(target);
   }

   private static boolean areAttackAnimationsEnabled(Mob mob) {
      return !(mob instanceof EntityNPCInterface npc && npc.display instanceof NpcAnimGroupMirror mirror && !mirror.cnpc$areAttackAnimationsEnabled());
   }

   private static boolean usesGeckoModel(Mob mob) {
      return mob instanceof EntityCustomNpc npc && npc.modelData != null && GECKO_CUSTOM_MODEL.equals(npc.modelData.getEntityName());
   }

   private static boolean invokeVanillaAttack(Mob mob, LivingEntity target) {
      NpcCombatState state = (NpcCombatState)mob;

      try {
         state.cnpc$setCallingVanillaAttack(true);
         return mob.doHurtTarget(target);
      } finally {
         state.cnpc$setCallingVanillaAttack(false);
      }
   }

   private static void playSound(Mob mob, @Nullable Sound soundData) {
      if (soundData != null && soundData.id() != null && !soundData.id().isBlank()) {
         ResourceLocation id = ResourceLocation.tryParse(soundData.id());
         if (id != null) {
            SoundEvent sound = (SoundEvent)BuiltInRegistries.SOUND_EVENT.getOptional(id).orElse(null);
            if (sound != null) {
               float randomness = Math.max(0.0F, soundData.randomness());
               float pitch = soundData.pitch() + (mob.getRandom().nextFloat() * 2.0F - 1.0F) * randomness;
               mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), sound, mob.getSoundSource(), soundData.volume(), pitch);
            }
         }
      }
   }
}
