package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.common.block.tiles.BookPileBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BookPileHorizontalBlock extends BookPileBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   private static final VoxelShape SHAPE_1_Z = Block.box(6.0, 0.0, 4.0, 10.0, 10.0, 12.0);
   private static final VoxelShape SHAPE_1_X = Block.box(4.0, 0.0, 6.0, 12.0, 10.0, 10.0);
   private static final VoxelShape SHAPE_2_Z = Block.box(3.0, 0.0, 4.0, 13.0, 10.0, 12.0);
   private static final VoxelShape SHAPE_2_X = Block.box(4.0, 0.0, 3.0, 12.0, 10.0, 13.0);
   private static final VoxelShape SHAPE_3_Z = Block.box(1.0, 0.0, 4.0, 15.0, 10.0, 12.0);
   private static final VoxelShape SHAPE_3_X = Block.box(4.0, 0.0, 1.0, 12.0, 10.0, 15.0);
   private static final VoxelShape SHAPE_4_Z = Block.box(0.0, 0.0, 4.0, 16.0, 10.0, 12.0);
   private static final VoxelShape SHAPE_4_X = Block.box(4.0, 0.0, 0.0, 12.0, 10.0, 16.0);

   public BookPileHorizontalBlock(Properties properties) {
      super(properties, true);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false))
            .setValue(BOOKS, 1)
      );
   }

   private static VoxelShape getVoxelShape(BlockState state, boolean x) {
      return switch (state.getValue(BOOKS)) {
         case 2 -> x ? SHAPE_2_X : SHAPE_2_Z;
         case 3 -> x ? SHAPE_3_X : SHAPE_3_Z;
         case 4 -> x ? SHAPE_4_X : SHAPE_4_Z;
         default -> x ? SHAPE_1_X : SHAPE_1_Z;
      };
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING});
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.getBlock() instanceof BookPileBlock) {
         return (BlockState)blockstate.setValue(BOOKS, (Integer)blockstate.getValue(BOOKS) + 1);
      }

      FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
      boolean flag = fluidState.getType() == Fluids.WATER && fluidState.getAmount() == 8;
      return (BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, flag)).setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new BookPileBlockTile(pPos, pState, true);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      boolean x = ((Direction)state.getValue(FACING)).getAxis() == Axis.X;
      return getVoxelShape(state, x);
   }

   @Override
   protected int getBookIndex(BlockState state, BlockPos pos, Vec3 location) {
      Direction dir = (Direction)state.getValue(FACING);
      double dist = dir.getAxis() == Axis.Z ? location.x - pos.getX() : location.z - pos.getZ();
      if (dir == Direction.NORTH || dir == Direction.EAST) {
         dist = 1.0 - dist;
      }

      dist -= (1.0 - getVoxelShape(state, false).bounds().getXsize()) / 2.0;
      double f = dist / 0.25;
      return Mth.clamp((int)f, 0, (Integer)state.getValue(BOOKS) - 1);
   }
}
