package chovysapocalypsemod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ConeBlock extends Block {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

   public ConeBlock() {
      super(
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.STONE)
            .strength(2.0F, 10.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
      );
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return true;
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 0;
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> Shapes.or(
            box(4.0, 0.0, 4.0, 12.0, 1.0, 12.0),
            new VoxelShape[]{
               box(5.0, 1.0, 5.0, 11.0, 4.5, 11.0),
               box(5.8, 4.5, 5.8, 10.3, 6.5, 10.3),
               box(6.3, 6.5, 6.3, 9.8, 8.5, 9.8),
               box(6.8, 8.5, 6.8, 9.3, 10.5, 9.3),
               box(7.3, 10.5, 7.3, 8.8, 11.5, 8.8)
            }
         );
         case EAST -> Shapes.or(
            box(4.0, 0.0, 4.0, 12.0, 1.0, 12.0),
            new VoxelShape[]{
               box(5.0, 1.0, 5.0, 11.0, 4.5, 11.0),
               box(5.7, 4.5, 5.8, 10.2, 6.5, 10.3),
               box(6.2, 6.5, 6.3, 9.7, 8.5, 9.8),
               box(6.7, 8.5, 6.8, 9.2, 10.5, 9.3),
               box(7.2, 10.5, 7.3, 8.7, 11.5, 8.8)
            }
         );
         case WEST -> Shapes.or(
            box(4.0, 0.0, 4.0, 12.0, 1.0, 12.0),
            new VoxelShape[]{
               box(5.0, 1.0, 5.0, 11.0, 4.5, 11.0),
               box(5.8, 4.5, 5.7, 10.3, 6.5, 10.2),
               box(6.3, 6.5, 6.2, 9.8, 8.5, 9.7),
               box(6.8, 8.5, 6.7, 9.3, 10.5, 9.2),
               box(7.3, 10.5, 7.2, 8.8, 11.5, 8.7)
            }
         );
         default -> Shapes.or(
            box(4.0, 0.0, 4.0, 12.0, 1.0, 12.0),
            new VoxelShape[]{
               box(5.0, 1.0, 5.0, 11.0, 4.5, 11.0),
               box(5.7, 4.5, 5.7, 10.2, 6.5, 10.2),
               box(6.2, 6.5, 6.2, 9.7, 8.5, 9.7),
               box(6.7, 8.5, 6.7, 9.2, 10.5, 9.2),
               box(7.2, 10.5, 7.2, 8.7, 11.5, 8.7)
            }
         );
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }
}
