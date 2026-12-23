package com.concorddeco.item;

import com.concorddeco.block.ReinforcedDoorBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DoorValveItem extends Item {
   public DoorValveItem(Properties properties) {
      super(properties);
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      BlockState clicked = level.getBlockState(context.getClickedPos());
      if (context.getPlayer() != null && clicked.getBlock() instanceof ReinforcedDoorBlock door) {
         BlockPos var8 = door.anchorOf(clicked, context.getClickedPos());
         BlockState state = level.getBlockState(var8);
         if (!state.is(door)) {
            return InteractionResult.PASS;
         }

         ReinforcedDoorBlock.Side side = door.sideOf(state, var8, context.getPlayer().getEyePosition());
         return state.getValue(side.valve()) ? InteractionResult.PASS : door.putValve(state, level, var8, context.getPlayer(), context.getItemInHand(), side);
      } else {
         return InteractionResult.PASS;
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.door_valve.tooltip").withStyle(ChatFormatting.GRAY));
   }
}
