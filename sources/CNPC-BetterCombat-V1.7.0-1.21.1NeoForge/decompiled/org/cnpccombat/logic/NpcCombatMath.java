package org.cnpccombat.logic;

import java.util.ArrayList;
import java.util.List;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.entity.EntityNPCInterface;
import org.cnpccombat.api.NpcCombatState;

public final class NpcCombatMath {
   private static final double CNPC_DEFAULT_DELAY = 20.0;

   private NpcCombatMath() {
   }

   public static float attackDurationTicks(Mob mob, AttackHand hand) {
      double attackSpeed = itemAttackSpeed(hand.itemStack());
      if (!hand.isOffHand() && mob.getAttribute(Attributes.ATTACK_SPEED) != null) {
         double attr = mob.getAttributeValue(Attributes.ATTACK_SPEED);
         if (attr > 0.1 && Math.abs(attr - 4.0) > 0.001) {
            attackSpeed = attr;
         }
      }

      double dualMult = dualWieldingSpeedMultiplier(mob, hand);
      attackSpeed *= dualMult;
      double weaponDuration = 20.0 / Math.max(0.1, attackSpeed);
      double delayScale = cnpcDelayScale(mob);
      return (float)Math.max(1.0, weaponDuration * delayScale);
   }

   public static int attackIntervalTicks(Mob mob, AttackHand hand) {
      return Math.max(1, Math.round(attackDurationTicks(mob, hand)));
   }

   public static int attackIntervalForMob(Mob mob) {
      if (mob instanceof NpcCombatState state) {
         AttackHand hand = NpcAttackSelector.select(mob, state.cnpc$getComboCount());
         return hand == null ? cnpcRawDelay(mob) : attackIntervalTicks(mob, hand);
      } else {
         return cnpcRawDelay(mob);
      }
   }

   public static int impactTick(Mob mob, AttackHand hand) {
      float duration = attackDurationTicks(mob, hand);
      return Math.max(1, Math.round(duration * (float)hand.upswingRate()));
   }

   public static float animationUpswingRate(AttackHand hand) {
      try {
         return (float)hand.upswingRate();
      } catch (NoClassDefFoundError | ExceptionInInitializerError e) {
         return (float)Mth.clamp(hand.attack().upswing() * 0.5, 0.01, 0.99);
      }
   }

   public static double attackRange(Mob mob, AttackHand hand) {
      return attackRange(hand.attributes(), hand.attack());
   }

   public static double attackRange(WeaponAttributes attributes, Attack attack) {
      double rangeMultiplier = Math.max(0.05F, attack.rangeMultiplier());
      double legacy = attributes.attackRange();
      double range;
      if (legacy > 0.0) {
         range = legacy * rangeMultiplier;
      } else {
         range = (2.5 + attributes.rangeBonus()) * rangeMultiplier;
      }

      return Math.max(0.5, range);
   }

   private static double dualWieldingSpeedMultiplier(Mob mob, AttackHand hand) {
      if (!NpcAttackSelector.isDualWielding(mob)) {
         return 1.0;
      }

      try {
         Object config = Class.forName("net.bettercombat.BetterCombatMod").getMethod("getConfig").invoke(null);
         if (config != null && config.getClass().getField("dual_wielding_attack_speed_multiplier").get(config) instanceof Number number) {
            return Math.max(0.1, number.doubleValue());
         }
      } catch (Throwable var5) {
      }

      return 1.0;
   }

   private static double cnpcDelayScale(Mob mob) {
      return Math.max(1, cnpcRawDelay(mob)) / 20.0;
   }

   private static int cnpcRawDelay(Mob mob) {
      return mob instanceof EntityNPCInterface npc ? Math.max(1, npc.stats.melee.getDelay()) : 20;
   }

   private static double itemAttackSpeed(ItemStack stack) {
      double base = 4.0;
      List<AttributeModifier> modifiers = new ArrayList<>();
      stack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
         if (attribute.is(Attributes.ATTACK_SPEED)) {
            modifiers.add(modifier);
         }
      });
      return Math.max(0.1, applyModifiers(base, modifiers));
   }

   private static double applyModifiers(double base, List<AttributeModifier> modifiers) {
      double add = 0.0;
      double addBase = 0.0;
      double multiplyTotal = 1.0;

      for (AttributeModifier modifier : modifiers) {
         switch (modifier.operation()) {
            case ADD_VALUE:
               add += modifier.amount();
               break;
            case ADD_MULTIPLIED_BASE:
               addBase += modifier.amount();
               break;
            case ADD_MULTIPLIED_TOTAL:
               multiplyTotal *= 1.0 + modifier.amount();
         }
      }

      return (base + add + base * addBase) * multiplyTotal;
   }
}
