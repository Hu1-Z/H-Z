package net.mcreator.createstuffadditions.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class VeinMiningHandlerProcedure {
   public static double execute(LevelAccessor world, double maxBlock, double x, double y, double z, BlockState blockstate) {
      if (maxBlock <= 0.0) {
         return 0.0;
      }

      BlockPos pos = BlockPos.containing(x, y, z);
      BlockState currentState = world.getBlockState(pos);
      float destroySpeed = currentState.getDestroySpeed(world, pos);
      if (!(destroySpeed < 0.0F) && !(destroySpeed >= 50.0F)) {
         double totalBlock = 0.0;
         if (world instanceof ServerLevel serverLevel) {
            Block.dropResources(currentState, serverLevel, pos, null);
         }

         world.destroyBlock(pos, false);
         double remaining = maxBlock - 1.0;
         if (remaining <= 0.0) {
            return 0.0;
         }

         if (world.getBlockState(pos.offset(1, 0, 0)).getBlock() == blockstate.getBlock()) {
            totalBlock += execute(world, remaining, x + 1.0, y, z, blockstate) + 1.0;
         }

         if (world.getBlockState(pos.offset(-1, 0, 0)).getBlock() == blockstate.getBlock()) {
            totalBlock += execute(world, remaining, x - 1.0, y, z, blockstate) + 1.0;
         }

         if (world.getBlockState(pos.offset(0, 0, 1)).getBlock() == blockstate.getBlock()) {
            totalBlock += execute(world, remaining, x, y, z + 1.0, blockstate) + 1.0;
         }

         if (world.getBlockState(pos.offset(0, 0, -1)).getBlock() == blockstate.getBlock()) {
            totalBlock += execute(world, remaining, x, y, z - 1.0, blockstate) + 1.0;
         }

         if (world.getBlockState(pos.offset(0, 1, 0)).getBlock() == blockstate.getBlock()) {
            totalBlock += execute(world, remaining, x, y + 1.0, z, blockstate) + 1.0;
         }

         if (world.getBlockState(pos.offset(0, -1, 0)).getBlock() == blockstate.getBlock()) {
            totalBlock += execute(world, remaining, x, y - 1.0, z, blockstate) + 1.0;
         }

         return totalBlock;
      } else {
         return 0.0;
      }
   }
}
