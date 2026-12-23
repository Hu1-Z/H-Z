package org.cnpccombat.logic;

import java.util.Arrays;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.ComboState;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.bettercombat.api.WeaponAttributes.Condition;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import noppes.npcs.entity.EntityNPCInterface;
import org.cnpccombat.api.NpcAnimGroupData;
import org.cnpccombat.api.NpcAnimGroupMirror;
import org.jetbrains.annotations.Nullable;

public final class NpcAttackSelector {
   private NpcAttackSelector() {
   }

   @Nullable
   public static WeaponAttributes attributesFor(LivingEntity entity, ItemStack stack) {
      WeaponAttributes override = overrideAttributes(entity);
      return override != null ? override : WeaponRegistry.getAttributes(stack);
   }

   @Nullable
   public static WeaponAttributes overrideAttributes(LivingEntity entity) {
      return AnimationGroupRegistry.get(animGroupOf(entity));
   }

   @Nullable
   public static String animGroupOf(LivingEntity entity) {
      if (entity instanceof EntityNPCInterface npc) {
         if (npc.level().isClientSide) {
            if (npc.display instanceof NpcAnimGroupMirror mirror) {
               String group = mirror.cnpc$getAnimGroupMirror();
               if (group != null && !group.isBlank()) {
                  return group;
               }
            }

            return null;
         } else {
            if (npc.ais instanceof NpcAnimGroupData data) {
               String group = data.cnpc$getAttackAnimGroup();
               if (group != null && !group.isBlank()) {
                  return group;
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   @Nullable
   public static String poseFor(LivingEntity entity, ItemStack stack) {
      String groupPose = AnimationGroupRegistry.poseOf(animGroupOf(entity));
      if (groupPose != null && !groupPose.isBlank()) {
         return groupPose;
      }

      WeaponAttributes weapon = WeaponRegistry.getAttributes(stack);
      return weapon == null ? null : weapon.pose();
   }

   public static boolean isTwoHandedPose(LivingEntity entity, ItemStack stack) {
      String group = animGroupOf(entity);
      if (AnimationGroupRegistry.poseOf(group) != null) {
         return AnimationGroupRegistry.isTwoHanded(group);
      }

      WeaponAttributes weapon = WeaponRegistry.getAttributes(stack);
      return weapon != null && weapon.isTwoHanded();
   }

   public static boolean hasOverride(LivingEntity entity) {
      return overrideAttributes(entity) != null;
   }

   public static boolean hasCombatWeapon(LivingEntity entity) {
      ItemStack stack = entity.getMainHandItem();
      return stack.getItem() instanceof ProjectileWeaponItem ? false : hasAttacks(attributesFor(entity, stack));
   }

   public static boolean isDualWielding(LivingEntity entity) {
      if (!(entity.getMainHandItem().getItem() instanceof ProjectileWeaponItem) && !(entity.getOffhandItem().getItem() instanceof ProjectileWeaponItem)) {
         String group = animGroupOf(entity);
         if (group != null && !group.isBlank()) {
            return false;
         }

         WeaponAttributes main = WeaponRegistry.getAttributes(entity.getMainHandItem());
         WeaponAttributes off = WeaponRegistry.getAttributes(entity.getOffhandItem());
         return hasAttacks(main) && !main.isTwoHanded() && hasAttacks(off) && !off.isTwoHanded();
      } else {
         return false;
      }
   }

   public static boolean isTwoHandedWielding(LivingEntity entity) {
      WeaponAttributes main = attributesFor(entity, entity.getMainHandItem());
      return hasAttacks(main) && main.isTwoHanded();
   }

   @Nullable
   public static AttackHand select(LivingEntity entity, int comboCount) {
      boolean dual = isDualWielding(entity);
      boolean offHand = dual && Math.floorMod(comboCount, 2) == 1;
      ItemStack stack = offHand ? entity.getOffhandItem() : entity.getMainHandItem();
      if (stack.getItem() instanceof ProjectileWeaponItem) {
         return null;
      }

      WeaponAttributes attributes = attributesFor(entity, stack);
      if (!hasAttacks(attributes)) {
         return null;
      }

      int handCombo = dual ? Math.max(0, comboCount - (offHand ? 1 : 0)) / 2 : Math.max(0, comboCount);
      Attack[] valid = Arrays.stream(attributes.attacks()).filter(a -> a != null && conditionsPass(a.conditions(), entity, offHand)).toArray(Attack[]::new);
      if (valid.length == 0) {
         return null;
      }

      int index = Math.floorMod(handCombo, valid.length);
      return new AttackHand(valid[index], new ComboState(index + 1, valid.length), offHand, attributes, stack);
   }

   private static boolean hasAttacks(@Nullable WeaponAttributes attributes) {
      return attributes != null && attributes.attacks() != null && attributes.attacks().length > 0;
   }

   private static boolean conditionsPass(@Nullable Condition[] conditions, LivingEntity entity, boolean offHandAttack) {
      return conditions != null && conditions.length != 0 ? Arrays.stream(conditions).allMatch(c -> conditionPasses(c, entity, offHandAttack)) : true;
   }

   private static boolean conditionPasses(@Nullable Condition condition, LivingEntity entity, boolean offHandAttack) {
      if (condition == null) {
         return true;
      }

      return switch (condition) {
         case NOT_DUAL_WIELDING -> !isDualWielding(entity);
         case DUAL_WIELDING_ANY -> isDualWielding(entity);
         case DUAL_WIELDING_SAME -> isDualWielding(entity) && entity.getMainHandItem().is(entity.getOffhandItem().getItem());
         case DUAL_WIELDING_SAME_CATEGORY -> {
            if (!isDualWielding(entity)) {
               yield false;
            } else {
               WeaponAttributes main = WeaponRegistry.getAttributes(entity.getMainHandItem());
               WeaponAttributes off = WeaponRegistry.getAttributes(entity.getOffhandItem());
               yield main != null && off != null && main.category() != null && !main.category().isBlank() && main.category().equals(off.category());
            }
         }
         case NO_OFFHAND_ITEM -> isTwoHandedWielding(entity) || entity.getOffhandItem().isEmpty();
         case OFF_HAND_SHIELD -> !isTwoHandedWielding(entity) && !isDualWielding(entity) && entity.getOffhandItem().getItem() instanceof ShieldItem;
         case MAIN_HAND_ONLY -> !offHandAttack;
         case OFF_HAND_ONLY -> offHandAttack;
         case MOUNTED -> entity.isPassenger();
         case NOT_MOUNTED -> !entity.isPassenger();
         default -> throw new MatchException(null, null);
      };
   }
}
