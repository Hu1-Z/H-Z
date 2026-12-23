package net.luckystudio.cozyhome.block.util.interfaces;

import java.util.List;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.ModLiquidCompat;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public interface WaterHoldingBlock {
   float getLiquidLevelHeight(BlockState var1);

   List<Direction> getDirectionsToPull(BlockState var1);

   List<BlockPos> getPositionsToPull(BlockState var1, Level var2, BlockPos var3);

   default BlockPos pullingPos(BlockState state, Level world, BlockPos pos) {
      for (BlockPos pullPos : this.getPositionsToPull(state, world, pos)) {
         BlockState pullState = world.getBlockState(pullPos);
         if (isValidLiquidSource(pullState, world)) {
            return pullPos;
         }
      }

      return null;
   }

   static boolean isValidLiquidSource(BlockState state, Level world) {
      return ModLiquidCompat.isValidLiquidSource(state, world);
   }

   boolean isFull(BlockState var1);

   default void setTriggered(BlockState state, Level world, BlockPos pos, boolean triggered) {
      world.setBlock(pos, (BlockState)state.setValue(BlockStateProperties.TRIGGERED, triggered), 3);
   }

   void addLiquid(BlockState var1, Level var2, BlockPos var3, BlockState var4, BlockPos var5);

   void removeLiquid(BlockState var1, Level var2, BlockPos var3);

   static boolean trySoup(Item item, Level world, BlockPos pos, Player player, InteractionHand hand, ContainsBlock contents) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
      boolean isSupplementariesSoup = id.toString().equals("supplementaries:soap");
      if (isSupplementariesSoup) {
         if (world.getBlockEntity(pos) instanceof AbstractWaterHoldingBlockEntity blockEntity && contents == ContainsBlock.WATER) {
            blockEntity.soupTime += 200;
            ItemUtils.startUsingInstantly(world, player, hand);
            return true;
         }

         player.displayClientMessage(Component.translatable("message.cozyhome.needs_liquid"), true);
      }

      return false;
   }

   static ItemInteractionResult toggleSwitch(BlockState state, Level world, BlockPos pos, Player player) {
      if (state.getBlock() instanceof WaterHoldingBlock waterHoldingBlock) {
         if (!player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         }

         boolean newTriggered = !(Boolean)state.getValue(BlockStateProperties.TRIGGERED);
         waterHoldingBlock.setTriggered(state, world, pos, newTriggered);
         if (newTriggered) {
            player.displayClientMessage(
               Component.translatable(
                  waterHoldingBlock.pullingPos(state, world, pos) == null ? "message.cozyhome.needs_liquid_source_nearby" : "message.cozyhome.liquid_flow_on"
               ),
               true
            );
         } else {
            player.displayClientMessage(Component.translatable("message.cozyhome.liquid_flow_off"), true);
         }

         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }
}
