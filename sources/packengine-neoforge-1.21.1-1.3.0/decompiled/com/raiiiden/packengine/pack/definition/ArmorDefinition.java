package com.raiiiden.packengine.pack.definition;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem.Type;
import org.jetbrains.annotations.Nullable;

public record ArmorDefinition(
   String namespace,
   String id,
   String displayName,
   String translationKey,
   List<String> lore,
   List<String> loreTranslationKeys,
   @Nullable ResourceLocation icon,
   @Nullable ResourceLocation creativeTab,
   ArmorDefinition.Slot slot,
   ArmorDefinition.Part renderAs,
   ResourceLocation model,
   ResourceLocation texture,
   @Nullable ResourceLocation animation,
   String idleAnimation,
   List<String> hiddenBones,
   Set<ArmorDefinition.SkinRegion> hideSkinLayer,
   int armor,
   float toughness,
   float knockbackResistance,
   int durability,
   int enchantability,
   String repairIngredient,
   @Nullable ResourceLocation equipSound,
   boolean fireResistant,
   int stackSize,
   List<ArmorDefinition.Attribute> attributes,
   Map<String, Object> extensions,
   BakedIcon bakedIcon
) {
   public String registryPath() {
      return this.namespace + "_" + this.id;
   }

   @Nullable
   public <T> T extension(String key, Class<T> type) {
      Object value = this.extensions.get(key);
      return type.isInstance(value) ? type.cast(value) : null;
   }

   public record Attribute(ResourceLocation attribute, double amount, ArmorDefinition.Operation operation) {
   }

   public enum Operation {
      ADD,
      MULTIPLY_BASE,
      MULTIPLY_TOTAL;
   }

   public enum Part {
      HEAD(EquipmentSlot.HEAD),
      CHEST(EquipmentSlot.CHEST),
      LEGS(EquipmentSlot.LEGS),
      FEET(EquipmentSlot.FEET),
      BODY(EquipmentSlot.CHEST);

      public final EquipmentSlot slot;

      Part(EquipmentSlot slot) {
         this.slot = slot;
      }
   }

   public enum SkinRegion {
      HEAD,
      CHEST,
      LEGS;
   }

   public enum Slot {
      HEAD(EquipmentSlot.HEAD, Type.HELMET),
      CHEST(EquipmentSlot.CHEST, Type.CHESTPLATE),
      LEGS(EquipmentSlot.LEGS, Type.LEGGINGS),
      FEET(EquipmentSlot.FEET, Type.BOOTS),
      NONE(null, Type.CHESTPLATE);

      @Nullable
      public final EquipmentSlot equipmentSlot;
      public final Type armorType;

      Slot(@Nullable EquipmentSlot equipmentSlot, Type armorType) {
         this.equipmentSlot = equipmentSlot;
         this.armorType = armorType;
      }
   }
}
