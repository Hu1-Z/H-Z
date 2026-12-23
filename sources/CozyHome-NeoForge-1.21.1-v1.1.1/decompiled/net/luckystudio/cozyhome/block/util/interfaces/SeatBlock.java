package net.luckystudio.cozyhome.block.util.interfaces;

import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public interface SeatBlock {
   float getSeatRotation(BlockState var1, Level var2, BlockPos var3);

   float getSeatHeight(BlockState var1);

   static ItemInteractionResult sitDown(BlockState state, Level world, BlockPos pos, Player player) {
      if (world.isClientSide) {
         return ItemInteractionResult.SUCCESS;
      }

      if (state.getBlock() instanceof SeatBlock seatBlock && !(Boolean)state.getValue(BlockStateProperties.TRIGGERED)) {
         SeatEntity seat = new SeatEntity(ModEntities.SEAT_ENTITY, world);
         seat.setPos(pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F);
         seat.setYRot(seatBlock.getSeatRotation(state, world, pos));
         seat.absRotateTo(seatBlock.getSeatRotation(state, world, pos), 0.0F);
         if (!world.addFreshEntity(seat)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         } else if (!player.startRiding(seat)) {
            seat.remove(RemovalReason.DISCARDED);
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         } else {
            world.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockStateProperties.TRIGGERED, true));
            return ItemInteractionResult.SUCCESS;
         }
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }
}
