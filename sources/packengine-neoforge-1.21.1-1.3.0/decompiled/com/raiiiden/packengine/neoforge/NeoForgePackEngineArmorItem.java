package com.raiiiden.packengine.neoforge;

import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorMaterial.Layer;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

public class NeoForgePackEngineArmorItem extends PackEngineArmorItem {
   public NeoForgePackEngineArmorItem(ArmorDefinition definition) {
      super(definition);
   }

   @Nullable
   public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, Layer layer, boolean innerModel) {
      return this.definition().texture();
   }

   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      Item proxy = this.vanillaCounterpart();
      return proxy != null ? ((Enchantment)enchantment.value()).isSupportedItem(new ItemStack(proxy)) : super.supportsEnchantment(stack, enchantment);
   }

   public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      Item proxy = this.vanillaCounterpart();
      return proxy != null ? ((Enchantment)enchantment.value()).isPrimaryItem(new ItemStack(proxy)) : super.isPrimaryItemFor(stack, enchantment);
   }

   @Nullable
   private Item vanillaCounterpart() {
      return switch (this.definition().slot()) {
         case HEAD -> Items.IRON_HELMET;
         case CHEST -> Items.IRON_CHESTPLATE;
         case LEGS -> Items.IRON_LEGGINGS;
         case FEET -> Items.IRON_BOOTS;
         case NONE -> null;
      };
   }
}
