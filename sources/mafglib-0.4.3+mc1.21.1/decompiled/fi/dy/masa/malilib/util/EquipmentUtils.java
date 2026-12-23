package fi.dy.masa.malilib.util;

import fi.dy.masa.malilib.mixin.entity.IMixinAnimalArmorItem;
import java.util.Objects;
import javax.annotation.Nonnull;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.AnimalArmorItem.BodyType;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

public class EquipmentUtils {
   public static boolean isAnyWeapon(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isMeleeWeapon(stack) || isRangedWeapon(stack) || isTrident(stack) || isMace(stack) : false;
   }

   public static boolean isMeleeWeapon(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         Item item = stack.getItem();
         if (item instanceof MaceItem || item instanceof AxeItem) {
            return true;
         } else {
            return !(item instanceof ProjectileWeaponItem) && !(item instanceof TridentItem)
               ? stack.is(ItemTags.WEAPON_ENCHANTABLE) || isSword(stack) || isAxe(stack) || isMace(stack) || isSpear(stack)
               : false;
         }
      } else {
         return false;
      }
   }

   public static boolean isSword(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("_sword") : false;
   }

   public static boolean isAxe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("_axe") : false;
   }

   public static boolean isSpear(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("_spear") : false;
   }

   public static boolean isMace(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof MaceItem : false;
   }

   public static boolean isRangedWeapon(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof ProjectileWeaponItem || isTrident(stack) : false;
   }

   public static boolean isTrident(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof TridentItem : false;
   }

   public static boolean isAnyTool(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isRegularTool(stack) || isMiscTool(stack) : false;
   }

   public static boolean isRegularTool(ItemStack stack) {
      return stack != null && !stack.isEmpty()
         ? (stack.is(ItemTags.MINING_ENCHANTABLE) || isPickAxe(stack) || isAxe(stack) || isHoe(stack) || isShovel(stack)) && stack.has(DataComponents.TOOL)
         : false;
   }

   public static boolean isPickAxe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("_pickaxe") : false;
   }

   public static boolean isShovel(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("_shovel") : false;
   }

   public static boolean isHoe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("_hoe") : false;
   }

   public static boolean isMiscTool(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isShears(stack) || isFlintAndSteel(stack) || isFishingRod(stack) || isBrush(stack) : false;
   }

   public static boolean isShears(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof ShearsItem : false;
   }

   public static boolean isFlintAndSteel(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof FlintAndSteelItem : false;
   }

   public static boolean isFishingRod(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof FishingRodItem : false;
   }

   public static boolean isBrush(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof BrushItem : false;
   }

   public static Pair<Double, Double> getDamageAndSpeedAttributes(ItemStack stack) {
      double speed = -1.0;
      double damage = -1.0;
      if (stack != null && !stack.isEmpty()) {
         if (stack.has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            ItemAttributeModifiers attrib = (ItemAttributeModifiers)stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (attrib != null) {
               for (Entry entry : attrib.modifiers()) {
                  if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) {
                     damage = entry.modifier().amount();
                  } else if (entry.attribute().equals(Attributes.ATTACK_SPEED)) {
                     speed = entry.modifier().amount();
                  }
               }
            }
         }

         return Pair.of(damage, speed);
      } else {
         return Pair.of(damage, speed);
      }
   }

   public static boolean isCorrectTool(ItemStack stack, @Nonnull BlockState state) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      if (!stack.has(DataComponents.TOOL)) {
         return false;
      }

      Tool toolComponent = (Tool)stack.get(DataComponents.TOOL);
      return toolComponent != null && toolComponent.isCorrectForDrops(state);
   }

   public static float getMiningSpeed(ItemStack stack, @Nullable BlockState state) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.has(DataComponents.TOOL)) {
            Tool toolComponent = (Tool)stack.get(DataComponents.TOOL);
            if (toolComponent != null) {
               if (state != null) {
                  return toolComponent.getMiningSpeed(state);
               }

               return toolComponent.defaultMiningSpeed();
            }
         }

         return -1.0F;
      } else {
         return -1.0F;
      }
   }

   public static boolean isAnyArmor(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isHumanoidArmor(stack) || isShield(stack) || isAnyAnimalArmor(stack) : false;
   }

   public static boolean isShield(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? stack.getItem() instanceof ShieldItem : false;
   }

   public static boolean isHumanoidArmor(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof ArmorItem && stack.has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            ItemAttributeModifiers attrib = (ItemAttributeModifiers)stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (attrib != null) {
               for (Entry entry : attrib.modifiers()) {
                  if (entry.attribute().equals(Attributes.ARMOR) && entry.slot() != EquipmentSlotGroup.MAINHAND && entry.slot() != EquipmentSlotGroup.OFFHAND) {
                     return true;
                  }
               }
            }
         }

         return stack.is(ItemTags.EQUIPPABLE_ENCHANTABLE);
      } else {
         return false;
      }
   }

   public static boolean matchArmorSlot(ItemStack stack, @Nonnull EquipmentSlot slot) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof ArmorItem && stack.has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            ItemAttributeModifiers attrib = (ItemAttributeModifiers)stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            EquipmentSlotGroup attributeSlot = EquipmentSlotGroup.bySlot(slot);
            if (attrib != null) {
               for (Entry entry : attrib.modifiers()) {
                  if (entry.attribute().equals(Attributes.ARMOR) && entry.slot() == attributeSlot) {
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isAnyAnimalArmor(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? Objects.equals(getEquipmentSlot(stack), EquipmentSlotGroup.BODY) : false;
   }

   public static boolean isHorseArmor(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         return stack.getItem() instanceof AnimalArmorItem armor ? ((IMixinAnimalArmorItem)armor).malilib_getAnimalArmorType() == BodyType.EQUESTRIAN : false;
      } else {
         return false;
      }
   }

   public static boolean isWolfArmor(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         return stack.getItem() instanceof AnimalArmorItem armor ? ((IMixinAnimalArmorItem)armor).malilib_getAnimalArmorType() == BodyType.CANINE : false;
      } else {
         return false;
      }
   }

   @Nullable
   public static EquipmentSlotGroup getEquipmentSlot(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof ArmorItem && stack.has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            ItemAttributeModifiers attrib = (ItemAttributeModifiers)stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (attrib != null) {
               for (Entry entry : attrib.modifiers()) {
                  if (entry.attribute().equals(Attributes.ARMOR)) {
                     return entry.slot();
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static int getEnchantmentLevel(ItemStack stack, @Nonnull ResourceKey<Enchantment> enchantment) {
      if (stack != null && !stack.isEmpty()) {
         ItemEnchantments enchants = stack.getEnchantments();
         if (!enchants.equals(ItemEnchantments.EMPTY)) {
            for (Holder<Enchantment> entry : enchants.keySet()) {
               if (entry.is(enchantment)) {
                  return enchants.getLevel(entry);
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static int hasSameOrBetterEnchantment(ItemStack testedStack, ItemStack previous, ResourceKey<Enchantment> enchantment) {
      return getEnchantmentLevel(testedStack, enchantment) - getEnchantmentLevel(previous, enchantment);
   }

   public static boolean hasSilkTouch(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.SILK_TOUCH) > 0;
   }

   public static boolean hasFortune(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.FORTUNE) > 0;
   }

   public static boolean hasMending(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.MENDING) > 0;
   }

   public static boolean hasUnbreaking(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.UNBREAKING) > 0;
   }

   public static boolean hasLooting(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.LOOTING) > 0;
   }

   public static boolean hasSmite(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.SMITE) > 0;
   }

   public static boolean hasSharpness(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.SHARPNESS) > 0;
   }

   public static boolean hasBane(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.BANE_OF_ARTHROPODS) > 0;
   }

   public static boolean hasImpaling(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.IMPALING) > 0;
   }

   public static boolean hasDensity(ItemStack stack) {
      return getEnchantmentLevel(stack, Enchantments.DENSITY) > 0;
   }

   public static boolean isSilkAxe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isAxe(stack) && hasSilkTouch(stack) : false;
   }

   public static boolean isSilkHoe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isHoe(stack) && hasSilkTouch(stack) : false;
   }

   public static boolean isSilkPickaxe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isPickAxe(stack) && hasSilkTouch(stack) : false;
   }

   public static boolean isFortuneAxe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isAxe(stack) && hasFortune(stack) : false;
   }

   public static boolean isFortuneHoe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isHoe(stack) && hasFortune(stack) : false;
   }

   public static boolean isFortunePickaxe(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? isPickAxe(stack) && hasFortune(stack) : false;
   }
}
