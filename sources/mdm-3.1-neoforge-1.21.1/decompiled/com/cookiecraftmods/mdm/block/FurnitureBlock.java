package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.block.entity.DecorationPlacementBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FurnitureBlock extends Block implements EntityBlock {
   protected FurnitureBlock(Properties properties) {
      super(properties.dynamicShape());
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DecorationPlacementBlockEntity(pos, state);
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      FurnitureFootprint.placeParts(level, pos, state);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (this instanceof MulticellFurniture) {
         FurnitureFootprint.placeParts(level, pos, state);
      } else {
         super.tick(state, level, pos, random);
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
      if (!state.is(replacement.getBlock())) {
         FurnitureFootprint.removeParts(level, pos, state);
      }

      super.onRemove(state, level, pos, replacement, moving);
   }
}
