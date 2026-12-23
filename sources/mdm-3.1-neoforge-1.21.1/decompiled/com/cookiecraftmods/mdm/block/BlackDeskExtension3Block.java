package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.block.entity.BlackDeskExtension3BlockEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlackDeskExtension3Block extends HorizontalFurnitureBlock implements EntityBlock {
   private final ImmutableMap<BlockState, VoxelShape> shapes = this.makeShapes();

   public BlackDeskExtension3Block() {
      super(
         Properties.of()
            .sound(SoundType.WOOD)
            .strength(1.0F, 10.0F)
            .noOcclusion()
            .isRedstoneConductor((bs, br, bp) -> false)
            .instrument(NoteBlockInstrument.BASEDRUM)
      );
   }

   private ImmutableMap<BlockState, VoxelShape> makeShapes() {
      return this.getShapeForEachState(
         state -> {
            return switch ((Direction)state.getValue(FACING)) {
               case NORTH -> Shapes.or(
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 1.0, 6.0, 15.0, 16.0), box(7.0, 1.0, 1.0, 15.0, 15.0, 15.0)}
               );
               case EAST -> Shapes.or(
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0), new VoxelShape[]{box(0.0, 0.0, 0.0, 15.0, 15.0, 6.0), box(1.0, 1.0, 7.0, 15.0, 15.0, 15.0)}
               );
               case WEST -> Shapes.or(
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0), new VoxelShape[]{box(1.0, 0.0, 10.0, 16.0, 15.0, 16.0), box(1.0, 1.0, 1.0, 15.0, 15.0, 9.0)}
               );
               default -> Shapes.or(
                  box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0), new VoxelShape[]{box(10.0, 0.0, 0.0, 16.0, 15.0, 15.0), box(1.0, 1.0, 1.0, 9.0, 15.0, 15.0)}
               );
            };
         }
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return (VoxelShape)this.shapes.get(state);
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

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BlackDeskExtension3BlockEntity(pos, state);
   }

   public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
      super.triggerEvent(state, world, pos, eventID, eventParam);
      BlockEntity blockEntity = world.getBlockEntity(pos);
      return blockEntity != null && blockEntity.triggerEvent(eventID, eventParam);
   }

   @Override
   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
      if (state.getBlock() != newState.getBlock()) {
         if (world.getBlockEntity(pos) instanceof BlackDeskExtension3BlockEntity be) {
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
      return world.getBlockEntity(pos) instanceof BlackDeskExtension3BlockEntity be ? AbstractContainerMenu.getRedstoneSignalFromContainer(be) : 0;
   }
}
