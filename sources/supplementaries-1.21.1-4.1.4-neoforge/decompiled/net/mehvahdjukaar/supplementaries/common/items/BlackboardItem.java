package net.mehvahdjukaar.supplementaries.common.items;

import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.supplementaries.common.items.components.BlackboardData;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.block.Block;

public class BlackboardItem extends BlockItem {
   public BlackboardItem(Block blockIn, Properties builder) {
      super(blockIn, builder);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      BlackboardData data = (BlackboardData)stack.get(ModComponents.BLACKBOARD.get());
      if (data != null) {
         data.addToTooltip(context, tooltipComponents::add, tooltipFlag);
      }
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
      BlackboardData data = (BlackboardData)pStack.get(ModComponents.BLACKBOARD.get());
      return data != null && !data.isEmpty() ? Optional.of(data) : Optional.empty();
   }
}
