package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.block.entity.Set1Island2BlockEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Set1Island2Block extends Block implements EntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public Set1Island2Block() {
      super(Properties.of().strength(1.0F, 10.0F).noOcclusion().isRedstoneConductor((bs, br, bp) -> false).instrument(NoteBlockInstrument.BASEDRUM));
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(
         state -> {
            return switch ((Direction)state.getValue(FACING)) {
               case NORTH -> Shapes.or(
                  box(0.0, 17.0, 1.0, 9.0, 18.0, 16.0),
                  new VoxelShape[]{
                     box(0.0, 0.0, 0.0, 9.0, 18.0, 1.0),
                     box(1.0, 0.0, 1.0, 8.0, 17.0, 16.0),
                     box(8.0, 15.0, 1.0, 9.0, 17.0, 16.0),
                     box(0.0, 15.0, 1.0, 1.0, 17.0, 15.0)
                  }
               );
               case EAST -> Shapes.or(
                  box(0.0, 17.0, 0.0, 15.0, 18.0, 9.0),
                  new VoxelShape[]{
                     box(15.0, 0.0, 0.0, 16.0, 18.0, 9.0),
                     box(0.0, 0.0, 1.0, 15.0, 17.0, 8.0),
                     box(0.0, 15.0, 8.0, 15.0, 17.0, 9.0),
                     box(1.0, 15.0, 0.0, 15.0, 17.0, 1.0)
                  }
               );
               case WEST -> Shapes.or(
                  box(1.0, 17.0, 7.0, 16.0, 18.0, 16.0),
                  new VoxelShape[]{
                     box(0.0, 0.0, 7.0, 1.0, 18.0, 16.0),
                     box(1.0, 0.0, 8.0, 16.0, 17.0, 15.0),
                     box(1.0, 15.0, 7.0, 16.0, 17.0, 8.0),
                     box(1.0, 15.0, 15.0, 15.0, 17.0, 16.0)
                  }
               );
               default -> Shapes.or(
                  box(7.0, 17.0, 0.0, 16.0, 18.0, 15.0),
                  new VoxelShape[]{
                     box(7.0, 0.0, 15.0, 16.0, 18.0, 16.0),
                     box(8.0, 0.0, 0.0, 15.0, 17.0, 15.0),
                     box(7.0, 15.0, 0.0, 8.0, 17.0, 15.0),
                     box(15.0, 15.0, 1.0, 16.0, 17.0, 15.0)
                  }
               );
            };
         }
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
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

   public InteractionResult useWithoutItem(BlockState blockstate, Level world, BlockPos pos, Player entity, BlockHitResult hit) {
      super.useWithoutItem(blockstate, world, pos, entity, hit);
      if (entity instanceof ServerPlayer player && world.getBlockEntity(pos) instanceof MenuProvider provider) {
         player.openMenu(provider);
      }

      return InteractionResult.SUCCESS;
   }

   public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof MenuProvider menuProvider ? menuProvider : null;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new Set1Island2BlockEntity(pos, state);
   }

   public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
      super.triggerEvent(state, world, pos, eventID, eventParam);
      BlockEntity blockEntity = world.getBlockEntity(pos);
      return blockEntity != null && blockEntity.triggerEvent(eventID, eventParam);
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
      if (state.getBlock() != newState.getBlock()) {
         if (world.getBlockEntity(pos) instanceof Set1Island2BlockEntity be) {
            Containers.dropContents(world, pos, be);
            world.updateNeighbourForOutputSignal(pos, this);
         }

         super.onRemove(state, world, pos, newState, isMoving);
      }
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos) {
      return world.getBlockEntity(pos) instanceof Set1Island2BlockEntity be ? AbstractContainerMenu.getRedstoneSignalFromContainer(be) : 0;
   }
}
