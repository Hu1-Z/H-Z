package net.mehvahdjukaar.supplementaries.common.items;

import java.util.List;
import java.util.Map;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.crafting.Ingredient;

public class ShulkerShellItem extends ArmorItem {
   public static final Reference<ArmorMaterial> TURTLE_MATERIAL = Registry.registerForHolder(
      BuiltInRegistries.ARMOR_MATERIAL,
      Supplementaries.res("shulker_shell"),
      new ArmorMaterial(
         Map.of(Type.BOOTS, 0, Type.LEGGINGS, 0, Type.CHESTPLATE, 0, Type.HELMET, 0, Type.BODY, 0),
         0,
         BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SHULKER_CLOSE),
         () -> Ingredient.EMPTY,
         List.of(new Layer(Supplementaries.res("shulker_shell"))),
         1.0F,
         0.2F
      )
   );

   public ShulkerShellItem(Properties properties) {
      super(TURTLE_MATERIAL, Type.HELMET, properties);
   }

   public boolean isEnchantable(ItemStack stack) {
      return false;
   }
}
