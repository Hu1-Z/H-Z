package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.client.render.GearClientExtensions;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class AccessoryItem extends Item {
   private final AccessoryDefinition definition;

   public AccessoryItem(AccessoryDefinition definition) {
      super(new Properties().stacksTo(definition.info().stackSize()));
      this.definition = definition;
   }

   public AccessoryDefinition definition() {
      return this.definition;
   }

   public Component getName(ItemStack stack) {
      return this.definition.info().name();
   }

   public boolean canFitInsideContainerItems() {
      return false;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      this.definition.info().appendLore(tooltip);
      tooltip.add(
         Component.translatable("tooltip.fracturepoint.accessory.kind", new Object[]{HelmetAccessories.kindName(this.definition.kind())})
            .withStyle(ChatFormatting.GRAY)
      );
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(GearClientExtensions.geoItem(() -> this.definition.model(), () -> this.definition.texture(), () -> this.definition.itemOffset()));
   }
}
