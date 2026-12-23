package me.xjqsh.lrtactical.api.item;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import me.xjqsh.lrtactical.api.LrTacticalAPI;
import me.xjqsh.lrtactical.api.melee.AttackResult;
import me.xjqsh.lrtactical.api.melee.MeleeAction;
import me.xjqsh.lrtactical.config.CommonConfig;
import me.xjqsh.lrtactical.item.index.MeleeWeaponIndex;
import me.xjqsh.lrtactical.item.melee.CombatData;
import me.xjqsh.lrtactical.network.NetworkHandler;
import me.xjqsh.lrtactical.network.message.SCustomSound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import org.jetbrains.annotations.Nullable;

public interface IMeleeWeapon extends ICustomItem {
   String ID_TAG = "MeleeWeaponId";
   String OVERRIDE_DISPLAY_ID = "DisplayId";
   ResourceLocation EMPTY = ResourceLocation.fromNamespaceAndPath("lrtactical", "empty");

   static IMeleeWeapon of(ItemStack stack) {
      return stack.getItem() instanceof IMeleeWeapon item ? item : null;
   }

   @Override
   default ResourceLocation getId(ItemStack stack) {
      CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      if (customData != null) {
         CompoundTag nbt = customData.copyTag();
         if (nbt.contains("MeleeWeaponId", 8)) {
            ResourceLocation rl = ResourceLocation.tryParse(nbt.getString("MeleeWeaponId"));
            return Objects.requireNonNullElse(rl, EMPTY);
         }
      }

      return EMPTY;
   }

   @Override
   default ResourceLocation getDisplayId(ItemStack stack) {
      CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      if (customData != null) {
         CompoundTag nbt = customData.copyTag();
         if (nbt.contains("DisplayId", 8)) {
            ResourceLocation rl = ResourceLocation.tryParse(nbt.getString("DisplayId"));
            return Objects.requireNonNullElse(rl, EMPTY);
         }
      }

      return this.getId(stack);
   }

   @Override
   default void setId(ItemStack stack, ResourceLocation id) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> nbt.putString("MeleeWeaponId", id.toString()));
      stack.getItem().verifyComponentsAfterLoad(stack);
   }

   @Override
   default boolean shouldBlockAttack() {
      return true;
   }

   @Override
   default boolean shouldBlockUse() {
      return true;
   }

   default int getAttackDelay(Player attacker, ItemStack stack, MeleeAction action) {
      return this.getAttackDelay(attacker, stack, action, 0);
   }

   default int getAttackDelay(Player attacker, ItemStack stack, MeleeAction action, int cnt) {
      return 0;
   }

   @Nullable
   default CombatData.MeleeMovement getAttackMovement(Player entity, ItemStack stack, MeleeAction action) {
      return null;
   }

   default boolean canAttack(Player attacker, ItemStack stack, MeleeAction action) {
      return true;
   }

   default Optional<MeleeWeaponIndex<?>> getMeleeIndex(ItemStack stack) {
      return LrTacticalAPI.getMeleeIndex(stack);
   }

   List<Entity> collectTargets(Player var1, ItemStack var2, MeleeAction var3, Vec3 var4, Vec3 var5);

   default void attack(Player attacker, ItemStack stack, MeleeAction action, List<Entity> targets) {
      this.attack(attacker, stack, action, targets, 0);
   }

   void attack(Player var1, ItemStack var2, MeleeAction var3, List<Entity> var4, int var5);

   @Deprecated
   default void attack(Player attacker, ItemStack stack, MeleeAction action, Vec3 origin, Vec3 direction) {
   }

   default AttackResult performAttack(Player attacker, Entity target, ItemStack stack, float base, float knockback) {
      if (!CommonHooks.onPlayerAttackTarget(attacker, target)) {
         return AttackResult.MISS;
      }

      if (!target.isAttackable()) {
         return AttackResult.MISS;
      }

      if (target.skipAttackInteraction(attacker)) {
         return AttackResult.MISS;
      }

      DamageSource source = attacker.damageSources().playerAttack(attacker);
      float modifier = attacker.level() instanceof ServerLevel serverLevel
         ? EnchantmentHelper.modifyDamage(serverLevel, stack, target, source, base) - base
         : 0.0F;
      boolean flag2 = attacker.fallDistance > 0.0F
         && !attacker.onGround()
         && !attacker.onClimbable()
         && !attacker.isInWater()
         && !attacker.hasEffect(MobEffects.BLINDNESS)
         && !attacker.isPassenger()
         && target instanceof LivingEntity;
      CriticalHitEvent hitResult = CommonHooks.fireCriticalHit(attacker, target, flag2, flag2 ? 1.5F : 1.0F);
      if (hitResult.isCriticalHit()) {
         base *= hitResult.getDamageMultiplier();
         flag2 = true;
      }

      int j = EnchantmentHelper.getEnchantmentLevel(
         attacker.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FIRE_ASPECT), attacker
      );
      if (target instanceof LivingEntity living && j > 0) {
         living.igniteForSeconds(j * 4);
      }

      if (target.invulnerableTime < (Integer)CommonConfig.MELEE_IGNORE_INVULNERABLE_TICK_THRESHOLD.get()) {
         target.invulnerableTime = 0;
      }

      boolean result = target.hurt(attacker.damageSources().playerAttack(attacker), base + modifier);
      if (!result) {
         return AttackResult.MISS;
      }

      if (target instanceof LivingEntity living) {
         living.knockback(knockback, Mth.sin(attacker.getYRot() * (float) (Math.PI / 180.0)), -Mth.cos(attacker.getYRot() * (float) (Math.PI / 180.0)));
      }

      if (attacker.level() instanceof ServerLevel serverLevel) {
         EnchantmentHelper.doPostAttackEffects(serverLevel, target, source);
      }

      if (flag2) {
         attacker.crit(target);
      }

      boolean killed = target instanceof LivingEntity living && living.isDeadOrDying();
      if (killed) {
         return flag2 ? AttackResult.CRIT_KILL : AttackResult.KILL;
      } else {
         return flag2 ? AttackResult.CRIT : AttackResult.HIT;
      }
   }

   static void playMeleeSound(Player entity, ResourceLocation id, String key, float volume, float pitch) {
      playMeleeSound(entity, id, key, volume, pitch, false);
   }

   static void playMeleeSoundToAttacker(Player entity, ResourceLocation id, String key, float volume, float pitch) {
      if (entity instanceof ServerPlayer player) {
         NetworkHandler.sendToClientPlayer(new SCustomSound(SCustomSound.SoundType.MELEE, id, key, entity.position(), volume, pitch), player);
      }
   }

   static void playMeleeSound(Player entity, ResourceLocation id, String key, float volume, float pitch, boolean exceptSelf) {
      SCustomSound packet = new SCustomSound(SCustomSound.SoundType.MELEE, id, key, entity.position(), volume, pitch);
      ServerPlayer p;
      if (exceptSelf && entity instanceof ServerPlayer player) {
         p = player;
      } else {
         p = null;
      }

      NetworkHandler.sendToNearbyPlayers(packet, entity.level(), entity.position(), 64.0, p);
   }

   default boolean canSprintingAttack() {
      return true;
   }

   @Override
   default boolean isSame(ItemStack i, ItemStack j) {
      IMeleeWeapon w1 = of(i);
      IMeleeWeapon w2 = of(j);
      if (w1 != null && w2 != null) {
         return w1.getId(i).equals(w2.getId(j));
      } else {
         return !i.isEmpty() && !j.isEmpty() ? false : i.isEmpty() && j.isEmpty();
      }
   }
}
