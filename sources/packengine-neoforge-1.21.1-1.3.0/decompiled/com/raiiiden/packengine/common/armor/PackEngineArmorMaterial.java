package com.raiiiden.packengine.common.armor;

import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class PackEngineArmorMaterial {
   private PackEngineArmorMaterial() {
   }

   public static Holder<ArmorMaterial> of(ArmorDefinition definition) {
      Map<Type, Integer> defense = new EnumMap<>(Type.class);

      for (Type type : Type.values()) {
         defense.put(type, definition.armor());
      }

      return Holder.direct(
         new ArmorMaterial(
            defense,
            definition.enchantability(),
            equipSound(definition),
            () -> repairIngredient(definition),
            List.of(new Layer(ResourceLocation.fromNamespaceAndPath(definition.namespace(), definition.id()))),
            definition.toughness(),
            definition.knockbackResistance()
         )
      );
   }

   private static Holder<SoundEvent> equipSound(ArmorDefinition definition) {
      ResourceLocation sound = definition.equipSound();
      return sound == null
         ? SoundEvents.ARMOR_EQUIP_GENERIC
         : BuiltInRegistries.SOUND_EVENT
            .getHolder(sound)
            .map(h -> (Holder<SoundEvent>)h)
            .orElseGet(() -> Holder.direct(SoundEvent.createVariableRangeEvent(sound)));
   }

   private static Ingredient repairIngredient(ArmorDefinition definition) {
      String raw = definition.repairIngredient();
      if (raw.isBlank()) {
         return Ingredient.EMPTY;
      }

      if (raw.startsWith("#")) {
         return Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(raw.substring(1))));
      }

      Item item = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.parse(raw));
      return item == Items.AIR ? Ingredient.EMPTY : Ingredient.of(new ItemLike[]{item});
   }
}
