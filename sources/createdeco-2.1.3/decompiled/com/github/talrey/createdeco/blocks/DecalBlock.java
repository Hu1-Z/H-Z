package com.github.talrey.createdeco.blocks;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DecalBlock extends FaceAttachedHorizontalDirectionalBlock implements IWrenchable {
   protected static final VoxelShape CEILING_AABB = Block.box(2.0, 14.0, 2.0, 14.0, 16.0, 14.0);
   protected static final VoxelShape FLOOR_AABB = Block.box(2.0, 0.0, 2.0, 14.0, 2.0, 14.0);
   protected static final VoxelShape NORTH_AABB = Block.box(2.0, 2.0, 14.0, 14.0, 14.0, 16.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(2.0, 2.0, 0.0, 14.0, 14.0, 2.0);
   protected static final VoxelShape WEST_AABB = Block.box(14.0, 2.0, 2.0, 16.0, 14.0, 14.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 2.0, 2.0, 2.0, 14.0, 14.0);

   public DecalBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(FACE, AttachFace.WALL)
      );
   }

   protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
      return null;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Direction direction = (Direction)state.getValue(FACING);

      return switch ((AttachFace)state.getValue(FACE)) {
         case FLOOR -> FLOOR_AABB;
         case CEILING -> CEILING_AABB;
         case WALL -> {
            switch (direction) {
               case EAST:
                  yield EAST_AABB;
               case WEST:
                  yield WEST_AABB;
               case SOUTH:
                  yield SOUTH_AABB;
               case NORTH:
               case UP:
               case DOWN:
                  yield NORTH_AABB;
               default:
                  throw new MatchException(null, null);
            }
         }
         default -> throw new MatchException(null, null);
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, FACE});
   }
}
