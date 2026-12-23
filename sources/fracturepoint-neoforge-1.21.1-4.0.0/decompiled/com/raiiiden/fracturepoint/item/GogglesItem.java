package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.client.render.GearClientExtensions;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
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

public class GogglesItem extends Item {
   private final GoggleDefinition definition;

   public GogglesItem(GoggleDefinition definition) {
      super(new Properties().stacksTo(definition.info().stackSize()));
      this.definition = definition;
   }

   public GoggleDefinition definition() {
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
      VisionDefinition vision = PackContent.vision(this.definition.vision());
      Component mode = (Component)(vision == null ? Component.literal(this.definition.vision().toString()) : vision.name());
      tooltip.add(Component.translatable("tooltip.fracturepoint.goggles.mode", new Object[]{mode}).withStyle(ChatFormatting.GREEN));
      tooltip.add(
         Component.translatable(this.definition.requiresBattery() ? "tooltip.fracturepoint.goggles.needs_battery" : "tooltip.fracturepoint.goggles.no_battery")
            .withStyle(ChatFormatting.GRAY)
      );
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(GearClientExtensions.centredGeoItem(() -> this.definition.model(), () -> this.definition.texture()));
   }
}
