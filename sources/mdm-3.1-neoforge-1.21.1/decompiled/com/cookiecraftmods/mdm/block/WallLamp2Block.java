package com.cookiecraftmods.mdm.block;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WallLamp2Block extends HorizontalFurnitureBlock {
   public static final BooleanProperty LIT = LightSwitch.LIT;
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public WallLamp2Block() {
      super(
         Properties.of()
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .lightLevel(blockstate -> blockstate.getValue(LIT) ? 15 : 0)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
      );
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(LIT, true));
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(7.0, 6.0, 11.0, 9.0, 10.0, 16.0);
            case EAST -> box(0.0, 6.0, 7.0, 5.0, 10.0, 9.0);
            case WEST -> box(11.0, 6.0, 7.0, 16.0, 10.0, 9.0);
            default -> box(7.0, 6.0, 0.0, 9.0, 10.0, 5.0);
         };
      });
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIT});
   }
}
