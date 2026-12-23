package com.railwayteam.railways.content.coupling.coupler;

import com.railwayteam.railways.content.coupling.coupler.neoforge.TrackCouplerBlockImpl;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class TrackCouplerBlock extends Block implements IBE<TrackCouplerBlockEntity>, IWrenchable {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final EnumProperty<TrackCouplerBlockEntity.AllowedOperationMode> MODE = EnumProperty.create(
      "mode", TrackCouplerBlockEntity.AllowedOperationMode.class
   );

   protected TrackCouplerBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState(
         (BlockState)((BlockState)this.defaultBlockState().setValue(POWERED, false)).setValue(MODE, TrackCouplerBlockEntity.AllowedOperationMode.BOTH)
      );
   }

   public static TrackCouplerBlock create(Properties properties) {
      return TrackCouplerBlockImpl.create(properties);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{POWERED}).add(new Property[]{MODE}));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      return (BlockState)this.defaultBlockState().setValue(POWERED, pContext.getLevel().hasNeighborSignal(pContext.getClickedPos()));
   }

   @Deprecated
   public boolean hasAnalogOutputSignal(@NotNull BlockState state) {
      return true;
   }

   @Deprecated
   public int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
      return level.getBlockEntity(pos) instanceof TrackCouplerBlockEntity te ? te.getTargetAnalogOutput() : 0;
   }

   public Class<TrackCouplerBlockEntity> getBlockEntityClass() {
      return TrackCouplerBlockEntity.class;
   }

   public BlockEntityType<? extends TrackCouplerBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends TrackCouplerBlockEntity>)CRBlockEntities.TRACK_COUPLER.get();
   }

   public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
      IBE.onRemove(state, worldIn, pos, newState);
   }

   public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pBlock, BlockPos pFromPos, boolean pIsMoving) {
      if (!pLevel.isClientSide) {
         boolean powered = (Boolean)pState.getValue(POWERED);
         if (powered != pLevel.hasNeighborSignal(pPos)) {
            if (powered) {
               pLevel.scheduleTick(pPos, this, 4);
            } else {
               pLevel.setBlock(pPos, (BlockState)pState.cycle(POWERED), 2);
            }
         }
      }
   }

   public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRand) {
      if ((Boolean)pState.getValue(POWERED) && !pLevel.hasNeighborSignal(pPos)) {
         pLevel.setBlock(pPos, (BlockState)pState.cycle(POWERED), 2);
      }
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      Level level = context.getLevel();
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      }

      BlockPos pos = context.getClickedPos();
      BlockState newState = (BlockState)state.cycle(MODE);
      level.setBlock(pos, newState, 3);
      Player player = context.getPlayer();
      if (player != null) {
         player.displayClientMessage(((TrackCouplerBlockEntity.AllowedOperationMode)newState.getValue(MODE)).getTranslatedName(), true);
      }

      return InteractionResult.SUCCESS;
   }
}
