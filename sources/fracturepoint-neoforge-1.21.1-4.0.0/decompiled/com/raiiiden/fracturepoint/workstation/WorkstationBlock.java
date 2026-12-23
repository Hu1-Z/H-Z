package com.raiiiden.fracturepoint.workstation;

import com.mojang.serialization.MapCodec;
import com.raiiiden.fracturepoint.init.FPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class WorkstationBlock extends BaseEntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   private final WorkstationBlock.WorkstationKind kind;

   public WorkstationBlock(WorkstationBlock.WorkstationKind kind, Properties properties) {
      super(properties);
      this.kind = kind;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(LIT, false));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return simpleCodec(properties -> new WorkstationBlock(this.kind, properties));
   }

   public WorkstationBlock.WorkstationKind getKind() {
      return this.kind;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, LIT});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof WorkstationBlockEntity blockEntity) {
         serverPlayer.openMenu(blockEntity, blockEntity::writeScreenOpeningData);
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
      if (!state.is(newState.getBlock())) {
         if (level.getBlockEntity(pos) instanceof WorkstationBlockEntity blockEntity) {
            Containers.dropContents(level, pos, blockEntity);
            level.updateNeighbourForOutputSignal(pos, this);
         }

         super.onRemove(state, level, pos, newState, moved);
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new WorkstationBlockEntity(this.kind, pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
      return level.isClientSide ? null : createTickerHelper(blockEntityType, FPBlocks.typeFor(this.kind), WorkstationBlockEntity::serverTick);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof WorkstationBlockEntity blockEntity ? AbstractContainerMenu.getRedstoneSignalFromContainer(blockEntity) : 0;
   }

   public static boolean isLit(BlockGetter level, BlockPos pos) {
      return (Boolean)level.getBlockState(pos).getValue(LIT);
   }

   public enum WorkstationKind {
      INDUSTRIAL_PRESS("industrial_press", 3, true, 200),
      BALLISTICS_BENCH("ballistics_bench", 9, false, 100);

      private final String name;
      private final int inputSlots;
      private final boolean hasFuel;
      private final int defaultProcessTime;

      WorkstationKind(String name, int inputSlots, boolean hasFuel, int defaultProcessTime) {
         this.name = name;
         this.inputSlots = inputSlots;
         this.hasFuel = hasFuel;
         this.defaultProcessTime = defaultProcessTime;
      }

      public String getName() {
         return this.name;
      }

      public Component title() {
         return Component.translatable("container.fracturepoint." + this.name);
      }

      public int inputSlots() {
         return this.inputSlots;
      }

      public boolean hasFuel() {
         return this.hasFuel;
      }

      public int fuelSlot() {
         return this.inputSlots;
      }

      public int outputSlot() {
         return this.inputSlots + (this.hasFuel ? 1 : 0);
      }

      public int totalSlots() {
         return this.outputSlot() + 1;
      }

      public int defaultProcessTime() {
         return this.defaultProcessTime;
      }

      public static WorkstationBlock.WorkstationKind byOrdinal(int ordinal) {
         WorkstationBlock.WorkstationKind[] values = values();
         return ordinal >= 0 && ordinal < values.length ? values[ordinal] : INDUSTRIAL_PRESS;
      }
   }
}
