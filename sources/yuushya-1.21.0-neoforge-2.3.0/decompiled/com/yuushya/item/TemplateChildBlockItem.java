package com.yuushya.item;

import java.util.List;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;

public class TemplateChildBlockItem extends BlockItem {
   private final String classType;
   private final String templateBlockName;
   private final String blockName;

   public TemplateChildBlockItem(Block block, Properties properties, String classType, String templateBlockName, String blockName) {
      super(block, properties);
      this.blockName = blockName;
      this.templateBlockName = templateBlockName;
      this.classType = classType;
   }

   public Component getName(ItemStack stack) {
      String blockDescriptionId = Util.makeDescriptionId(
         "block", this.classType.equals("remain") ? ResourceLocation.parse(this.blockName) : ResourceLocation.fromNamespaceAndPath("yuushya", this.blockName)
      );
      String templateBlockDescriptionId = Util.makeDescriptionId("item", ResourceLocation.fromNamespaceAndPath("yuushya", this.templateBlockName));
      return Component.translatable(templateBlockDescriptionId).append(" x ").append(Component.translatable(blockDescriptionId));
   }

   public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> tooltips, TooltipFlag tooltipFlag) {
   }
}
