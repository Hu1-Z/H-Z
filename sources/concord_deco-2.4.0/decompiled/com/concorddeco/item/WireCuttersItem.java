package com.concorddeco.item;

import com.concorddeco.block.BrunoSpiralBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class WireCuttersItem extends Item {
   public WireCuttersItem(Properties properties) {
      super(properties);
   }

   public static boolean holds(Player player) {
      return player.getMainHandItem().getItem() instanceof WireCuttersItem;
   }

   public static void wear(Player player) {
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() instanceof WireCuttersItem) {
         stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
      }
   }

   public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
      if (!level.isClientSide && state.getBlock() instanceof BrunoSpiralBlock) {
         stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
      }

      return true;
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.wire_cutters.tooltip").withStyle(ChatFormatting.GRAY));
   }
}
