package com.mrh0.createaddition.blocks.alternator;

import com.mrh0.createaddition.index.CABlockEntities;
import com.mrh0.createaddition.shapes.CAShapes;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class AlternatorBlock extends DirectionalKineticBlock implements IBE<AlternatorBlockEntity>, IRotate {
   public static final VoxelShaper ALTERNATOR_SHAPE = CAShapes.shape(0.0, 3.0, 0.0, 16.0, 13.0, 16.0).add(2.0, 2.0, 2.0, 14.0, 14.0, 14.0).forDirectional();

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return ALTERNATOR_SHAPE.get((Direction)state.getValue(FACING));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction preferred = this.getPreferredFacing(context);
      return (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown()) && preferred != null
         ? (BlockState)this.defaultBlockState().setValue(FACING, preferred)
         : super.getStateForPlacement(context);
   }

   public AlternatorBlock(Properties properties) {
      super(properties);
   }

   public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
      return face.getAxis() == ((Direction)state.getValue(FACING)).getAxis();
   }

   public Axis getRotationAxis(BlockState state) {
      return ((Direction)state.getValue(FACING)).getAxis();
   }

   public BlockEntityType<? extends AlternatorBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends AlternatorBlockEntity>)CABlockEntities.ALTERNATOR.get();
   }

   public Class<AlternatorBlockEntity> getBlockEntityClass() {
      return AlternatorBlockEntity.class;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.ALTERNATOR.create(pos, state);
   }

   public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      BlockEntity tileentity = state.hasBlockEntity() ? worldIn.getBlockEntity(pos) : null;
      if (tileentity != null && tileentity instanceof AlternatorBlockEntity) {
         ((AlternatorBlockEntity)tileentity).updateCache();
      }
   }
}
