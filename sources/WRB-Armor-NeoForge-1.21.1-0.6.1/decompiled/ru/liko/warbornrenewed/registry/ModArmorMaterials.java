package ru.liko.warbornrenewed.registry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.liko.warbornrenewed.Warbornrenewed;

public class ModArmorMaterials {
   public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "warbornrenewed");
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LEATHER = registerMaterial(
      "leather", createDefense(0, 0, 0, 0), 0, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.EMPTY
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> KEVLAR = registerMaterial(
      "kevlar", createDefense(1, 3, 5, 2), 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.5F, 0.0F, () -> Ingredient.EMPTY
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CERAMIC = registerMaterial(
      "ceramic", createDefense(2, 5, 7, 3), 12, SoundEvents.ARMOR_EQUIP_IRON, 2.5F, 0.05F, () -> Ingredient.EMPTY
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AR500_STEEL = registerMaterial(
      "ar500_steel", createDefense(2, 4, 6, 2), 10, SoundEvents.ARMOR_EQUIP_IRON, 2.0F, 0.1F, () -> Ingredient.EMPTY
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> UHMWPE = registerMaterial(
      "uhmwpe", createDefense(3, 6, 8, 3), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0F, 0.08F, () -> Ingredient.EMPTY
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COMPOSITE = registerMaterial(
      "composite", createDefense(3, 7, 9, 4), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.15F, () -> Ingredient.EMPTY
   );
   public static final DeferredHolder<ArmorMaterial, ArmorMaterial> TITANIUM = registerMaterial(
      "titanium", createDefense(4, 7, 9, 4), 20, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.5F, 0.2F, () -> Ingredient.EMPTY
   );

   public static void register(IEventBus eventBus) {
      ARMOR_MATERIALS.register(eventBus);
   }

   private static Map<Type, Integer> createDefense(int boots, int leggings, int chestplate, int helmet) {
      return (Map<Type, Integer>)Util.make(new EnumMap(Type.class), map -> {
         map.put(Type.BOOTS, boots);
         map.put(Type.LEGGINGS, leggings);
         map.put(Type.CHESTPLATE, chestplate);
         map.put(Type.HELMET, helmet);
         map.put(Type.BODY, chestplate);
      });
   }

   private static DeferredHolder<ArmorMaterial, ArmorMaterial> registerMaterial(
      String name,
      Map<Type, Integer> defense,
      int enchantability,
      Holder<SoundEvent> equipSound,
      float toughness,
      float knockbackResistance,
      Supplier<Ingredient> repairIngredient
   ) {
      return ARMOR_MATERIALS.register(
         name,
         () -> new ArmorMaterial(
            defense, enchantability, equipSound, repairIngredient, List.of(new Layer(Warbornrenewed.id(name))), toughness, knockbackResistance
         )
      );
   }
}
