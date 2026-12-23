package com.railwayteam.railways.content.conductor.whistle;

import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRShapes;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ConductorWhistleFlagBlock extends Block implements IBE<ConductorWhistleFlagBlockEntity> {
   public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

   public ConductorWhistleFlagBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(COLOR, DyeColor.RED)).setValue(FACING, Direction.NORTH));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction dir = context.getClickedFace();
      if (!dir.getAxis().isHorizontal()) {
         dir = context.getHorizontalDirection();
      }

      return (BlockState)((BlockState)this.defaultBlockState().setValue(COLOR, DyeColor.RED)).setValue(FACING, dir);
   }

   public Class<ConductorWhistleFlagBlockEntity> getBlockEntityClass() {
      return ConductorWhistleFlagBlockEntity.class;
   }

   public BlockEntityType<? extends ConductorWhistleFlagBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends ConductorWhistleFlagBlockEntity>)CRBlockEntities.CONDUCTOR_WHISTLE_FLAG.get();
   }

   public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
      IBE.onRemove(pState, pLevel, pPos, pNewState);
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return CRShapes.CONDUCTOR_WHISTLE_FLAG;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{COLOR, FACING});
   }
}
