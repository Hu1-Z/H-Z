package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;

public class DecoBlockItem extends BlockItem {
   protected final DecoBlock definition;

   public DecoBlockItem(Block block, Properties properties, DecoBlock definition) {
      super(block, properties);
      this.definition = definition;
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, level, tooltip, flag);
      tooltip.add(Component.translatable(this.definition.tooltipKey()).withStyle(ChatFormatting.GRAY));
      if (this.definition.isBlastproof()) {
         tooltip.add(Component.translatable("tooltip.concord_deco.blastproof").withStyle(ChatFormatting.DARK_GREEN));
      }

      if (this.getBlock() instanceof PaintableBlock && PaintableBlock.isPainted(stack)) {
         for (PaintableBlock.Part part : PaintableBlock.Part.values()) {
            DyeColor color = PaintableBlock.colorOf(stack, part);
            tooltip.add(
               Component.translatable("tooltip.concord_deco.paint." + part.key(), new Object[]{Component.translatable("color.minecraft." + color.getName())})
                  .withStyle(ChatFormatting.BLUE)
            );
         }
      }
   }
}
