package com.cookiecraftmods.mdm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StreetLaternTopBlock extends TransparentFurnitureBlock {
   public static final BooleanProperty LIT = LightSwitch.LIT;
   private static final VoxelShape SHAPE_NORTH = box(5.451949, 0.0, 5.451949, 10.548051, 9.0, 10.548051);

   public StreetLaternTopBlock() {
      super(
         Properties.of()
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .lightLevel(blockstate -> blockstate.getValue(LIT) ? 15 : 0)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(LIT, true));
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE_NORTH;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIT});
   }
}
