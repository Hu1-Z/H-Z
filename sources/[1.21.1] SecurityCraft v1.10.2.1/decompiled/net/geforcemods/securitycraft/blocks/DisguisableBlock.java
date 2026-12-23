package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

public abstract class DisguisableBlock extends OwnableBlock implements IOverlayDisplay, SimpleWaterloggedBlock, IDisguisable {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   protected DisguisableBlock(Properties properties) {
      super(properties);
   }

   public static boolean isNormalCube(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != state.getBlock()
         ? disguisedState.isRedstoneConductor(level, pos)
         : state.isSolid() && state.isCollisionShapeFullBlock(level, pos);
   }

   public static boolean isSuffocating(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != state.getBlock()
         ? disguisedState.isSuffocating(level, pos)
         : state.blocksMotion() && state.isCollisionShapeFullBlock(level, pos);
   }

   public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      AuxiliaryLightManager lightManager = level.getAuxLightManager(pos);
      int lightValue = 0;
      if (lightManager != null) {
         lightValue = lightManager.getLightAt(pos);
      }

      return lightValue > 0 ? lightValue : super.getLightEmission(state, level, pos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
   }

   public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getSoundType(level, pos, entity) : super.getSoundType(state, level, pos, entity);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getShape(level, pos, ctx) : super.getShape(state, level, pos, ctx);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getCollisionShape(level, pos, ctx) : super.getCollisionShape(state, level, pos, ctx);
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getOcclusionShape(level, pos) : super.getOcclusionShape(state, level, pos);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getShadeBrightness(level, pos) : super.getShadeBrightness(state, level, pos);
   }

   public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this ? disguisedState.getLightBlock(level, pos) : super.getLightBlock(state, level, pos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos) {
      return IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
   }

   @Override
   public ItemStack getDisplayStack(Level level, BlockState state, BlockPos pos) {
      return this.getDisguisedStack(level, pos);
   }

   @Override
   public boolean shouldShowSCInfo(Level level, BlockState state, BlockPos pos) {
      return this.getDisguisedStack(level, pos).getItem() == this.asItem();
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return IDisguisable.shouldPickBlockDisguise(level, pos, player)
         ? this.getDisguisedStack(level, pos)
         : super.getCloneItemStack(state, target, level, pos, player);
   }

   public boolean hasDynamicLightEmission(BlockState state) {
      return true;
   }
}
