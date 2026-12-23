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
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ModernChandelier1Block extends HorizontalFurnitureBlock {
   public static final BooleanProperty LIT = LightSwitch.LIT;
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public ModernChandelier1Block() {
      super(
         Properties.of()
            .sound(SoundType.GLASS)
            .strength(1.0F, 10.0F)
            .lightLevel(blockstate -> blockstate.getValue(LIT) ? 15 : 0)
            .noOcclusion()
            .hasPostProcess((bs, br, bp) -> (Boolean)bs.getValue(LIT))
            .emissiveRendering((bs, br, bp) -> (Boolean)bs.getValue(LIT))
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(LIT, true));
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(state -> {
         return switch ((Direction)state.getValue(FACING)) {
            case NORTH -> box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
            case EAST -> box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
            case WEST -> box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
            default -> box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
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
