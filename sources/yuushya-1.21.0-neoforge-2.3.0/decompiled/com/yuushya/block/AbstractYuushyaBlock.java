package com.yuushya.block;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jetbrains.annotations.NotNull;

public class AbstractYuushyaBlock extends Block {
   private final Integer tipLines;

   public AbstractYuushyaBlock(Properties properties, Integer tipLines) {
      super(properties);
      this.tipLines = tipLines;
   }

   public void appendHoverText(@NotNull ItemStack itemStack, TooltipContext context, @NotNull List<Component> tooltips, @NotNull TooltipFlag tooltipFlag) {
      for (int i = 1; i <= this.tipLines; i++) {
         tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
      }
   }
}
