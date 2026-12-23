package com.ordana.immersive_weathering.items.materials;

import com.ordana.immersive_weathering.reg.ModItems;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class FlowerCrownMaterial {
   private static final EnumMap<Type, Integer> DEFENSE = new EnumMap<>(Type.class);
   private static final ArmorMaterial RAW;
   public static final Holder<ArmorMaterial> INSTANCE;

   private FlowerCrownMaterial() {
   }

   static {
      for (Type t : Type.values()) {
         DEFENSE.put(t, 0);
      }

      RAW = new ArmorMaterial(
         DEFENSE,
         64,
         SoundEvents.ARMOR_EQUIP_LEATHER,
         () -> Ingredient.of(new ItemLike[]{(ItemLike)ModItems.AZALEA_FLOWERS.get()}),
         List.of(new Layer(ResourceLocation.fromNamespaceAndPath("immersive_weathering", "flower"))),
         0.0F,
         0.0F
      );
      INSTANCE = Holder.direct(RAW);
   }
}
