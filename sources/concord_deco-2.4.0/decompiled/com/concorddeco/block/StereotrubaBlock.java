package com.concorddeco.block;

import com.concorddeco.block.entity.StereotrubaBlockEntity;
import com.concorddeco.init.DecoBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public class StereotrubaBlock extends TripodBlock {
   public StereotrubaBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected InteractionResult useAnchor(BlockState state, Level level, BlockPos anchor, Player player, InteractionHand hand, BlockHitResult hit) {
      boolean emptyHanded = hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty();
      return !emptyHanded && !player.isSecondaryUseActive() ? InteractionResult.PASS : lookThrough(level, anchor);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide && type == this.definition.animatedType() ? (tickLevel, pos, tickState, entity) -> {
         if (entity instanceof StereotrubaBlockEntity stereo) {
            stereo.clientTick();
         }
      } : null;
   }
}
