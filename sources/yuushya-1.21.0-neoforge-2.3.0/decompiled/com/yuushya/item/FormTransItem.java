package com.yuushya.item;

import com.yuushya.block.blockstate.YuushyaBlockStates;
import com.yuushya.utils.YuushyaUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class FormTransItem extends AbstractToolItem {
   public FormTransItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   @Override
   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      Property<?> form = YuushyaUtils.getFormFromState(blockState);
      return form != null ? transformOneProperty(player, blockState, level, blockPos, handItemStack, form, false) : InteractionResult.PASS;
   }

   @Override
   public InteractionResult inMainHandLeftClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      Property<?> form = YuushyaUtils.getFormFromState(blockState);
      return form != null ? transformOneProperty(player, blockState, level, blockPos, handItemStack, form, true) : InteractionResult.PASS;
   }

   private static <T extends Comparable<T>> InteractionResult transformOneProperty(
      Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack, Property<T> property, boolean doGetPre
   ) {
      if (blockState.hasProperty(property)) {
         BlockState blockState2 = YuushyaBlockStates.cycleState(blockState, property, doGetPre);
         level.setBlock(blockPos, blockState2, 18);
         player.displayClientMessage(
            Component.translatable(
               handItemStack.getDescriptionId() + ".select", new Object[]{property.getName(), property.getName(blockState2.getValue(property))}
            ),
            true
         );
         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.PASS;
      }
   }
}
