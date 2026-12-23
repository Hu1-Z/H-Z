package com.railwayteam.railways.content.semaphore;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRShapes;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import java.util.function.Predicate;
import net.createmod.catnip.ghostblock.GhostBlocks;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SemaphoreBlock extends HorizontalDirectionalBlock implements IBE<SemaphoreBlockEntity>, IWrenchable {
   public static final MapCodec<SemaphoreBlock> CODEC = simpleCodec(SemaphoreBlock::new);
   public static final int placementHelperId = PlacementHelpers.register(new SemaphoreBlock.PlacementHelper());
   public static final int girderPlacementHelperId = PlacementHelpers.register(new SemaphoreBlock.GirderPlacementHelper());
   public static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");
   public static final BooleanProperty FULL = BooleanProperty.create("full");
   public static final BooleanProperty UPSIDE_DOWN = BooleanProperty.create("upside_down");

   public SemaphoreBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FLIPPED, false)).setValue(FULL, false)).setValue(UPSIDE_DOWN, false)
      );
   }

   protected MapCodec<? extends SemaphoreBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(
         pBuilder.add(new Property[]{FACING}).add(new Property[]{FLIPPED}).add(new Property[]{FULL}).add(new Property[]{UPSIDE_DOWN})
      );
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult ray) {
      IPlacementHelper helper = PlacementHelpers.get(girderPlacementHelperId);
      if (helper.matchesItem(stack)) {
         ItemInteractionResult result = helper.getOffset(player, world, state, pos, ray).placeInWorld(world, (BlockItem)stack.getItem(), player, hand, ray);
         return result.consumesAction() ? result : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state == null) {
         return null;
      }

      Direction facing = context.getHorizontalDirection().getOpposite();
      Vec3 look = context.getPlayer().getLookAngle();
      Vec3 cross = look.cross(new Vec3(facing.step()));
      boolean flipped = cross.y < 0.0;
      boolean upside_down = context.getClickedFace() == Direction.DOWN && !(Boolean)CRConfigs.server().semaphores.simplifiedPlacement.get();
      return (BlockState)((BlockState)((BlockState)state.setValue(FACING, facing)).setValue(FLIPPED, flipped)).setValue(UPSIDE_DOWN, upside_down);
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      Level world = context.getLevel();
      boolean upsideDownChanged = false;
      BlockState rotated;
      if (context.getClickedFace().getAxis() != Axis.Y) {
         if (context.getClickedFace() == state.getValue(FACING)) {
            rotated = (BlockState)state.cycle(FLIPPED);
         } else if (context.getClickedFace() == ((Direction)state.getValue(FACING)).getOpposite()
            && !(Boolean)CRConfigs.server().semaphores.simplifiedPlacement.get()) {
            rotated = (BlockState)state.cycle(UPSIDE_DOWN);
            upsideDownChanged = true;
         } else {
            rotated = (BlockState)state.setValue(FACING, context.getClickedFace());
         }
      } else {
         rotated = this.getRotatedBlockState(state, context.getClickedFace());
      }

      if (!rotated.canSurvive(world, context.getClickedPos())) {
         return InteractionResult.PASS;
      }

      KineticBlockEntity.switchToBlockState(world, context.getClickedPos(), this.updateAfterWrenched(rotated, context));
      if (upsideDownChanged) {
         BlockPos currentPos = context.getClickedPos().below();

         for (int i = 0; i < 16; i++) {
            BlockState blockState = world.getBlockState(currentPos);
            if (CRBlocks.SEMAPHORE.has(blockState)) {
               BlockState rotatedState = (BlockState)blockState.setValue(UPSIDE_DOWN, (Boolean)rotated.getValue(UPSIDE_DOWN));
               KineticBlockEntity.switchToBlockState(world, currentPos, Block.updateFromNeighbourShapes(rotatedState, world, currentPos));
            } else if (!CRTags.AllBlockTags.SEMAPHORE_POLES.matches(blockState)) {
               break;
            }

            currentPos = currentPos.below();
         }

         currentPos = context.getClickedPos().above();

         for (int i = 0; i < 16; i++) {
            BlockState blockState = world.getBlockState(currentPos);
            if (CRBlocks.SEMAPHORE.has(blockState)) {
               BlockState rotatedState = (BlockState)blockState.setValue(UPSIDE_DOWN, (Boolean)rotated.getValue(UPSIDE_DOWN));
               KineticBlockEntity.switchToBlockState(world, currentPos, Block.updateFromNeighbourShapes(rotatedState, world, currentPos));
            } else if (!CRTags.AllBlockTags.SEMAPHORE_POLES.matches(blockState)) {
               break;
            }

            currentPos = currentPos.above();
         }
      }

      if (world.getBlockState(context.getClickedPos()) != state) {
         IWrenchable.playRotateSound(world, context.getClickedPos());
      }

      return InteractionResult.SUCCESS;
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
      BlockPos currentPos = pos.below();

      for (int i = 0; i < 16; i++) {
         BlockState blockState = world.getBlockState(currentPos);
         if (CRBlocks.SEMAPHORE.has(blockState)) {
            BlockState rotatedState = (BlockState)blockState.setValue(UPSIDE_DOWN, (Boolean)state.getValue(UPSIDE_DOWN));
            KineticBlockEntity.switchToBlockState(world, currentPos, Block.updateFromNeighbourShapes(rotatedState, world, currentPos));
         } else if (!CRTags.AllBlockTags.SEMAPHORE_POLES.matches(blockState)) {
            break;
         }

         currentPos = currentPos.below();
      }

      currentPos = pos.above();

      for (int i = 0; i < 16; i++) {
         BlockState blockState = world.getBlockState(currentPos);
         if (CRBlocks.SEMAPHORE.has(blockState)) {
            BlockState rotatedState = (BlockState)blockState.setValue(UPSIDE_DOWN, (Boolean)state.getValue(UPSIDE_DOWN));
            KineticBlockEntity.switchToBlockState(world, currentPos, Block.updateFromNeighbourShapes(rotatedState, world, currentPos));
         } else if (!CRTags.AllBlockTags.SEMAPHORE_POLES.matches(blockState)) {
            break;
         }

         currentPos = currentPos.above();
      }
   }

   public Class<SemaphoreBlockEntity> getBlockEntityClass() {
      return SemaphoreBlockEntity.class;
   }

   public BlockEntityType<? extends SemaphoreBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends SemaphoreBlockEntity>)CRBlockEntities.SEMAPHORE.get();
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      return CRShapes.SEMAPHORE.get((Direction)pState.getValue(FACING));
   }

   public static class GirderPlacementHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return CRTags.AllBlockTags.SEMAPHORE_POLES::matches;
      }

      public Predicate<BlockState> getStatePredicate() {
         return CRBlocks.SEMAPHORE::has;
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         Direction offsetDirection = ray.getLocation().subtract(Vec3.atCenterOf(pos)).y < 0.0 ? Direction.DOWN : Direction.UP;
         BlockPos newPos = pos.relative(offsetDirection);
         BlockState newState = world.getBlockState(newPos);
         if (!newState.canBeReplaced()) {
            newPos = pos.relative(offsetDirection.getOpposite());
            newState = world.getBlockState(newPos);
         }

         if (newState.canBeReplaced()) {
            Direction facing = ray.getDirection();
            return facing.getAxis() == Axis.Y ? PlacementOffset.fail() : PlacementOffset.success(newPos);
         } else {
            return PlacementOffset.fail();
         }
      }
   }

   public static class PlacementHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return CRBlocks.SEMAPHORE::isIn;
      }

      public Predicate<BlockState> getStatePredicate() {
         return state -> CRBlocks.SEMAPHORE.has(state) || CRTags.AllBlockTags.SEMAPHORE_POLES.matches(state);
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         Direction offsetDirection = ray.getLocation().subtract(Vec3.atCenterOf(pos)).y < 0.0 ? Direction.DOWN : Direction.UP;
         BlockPos newPos = pos.relative(offsetDirection);
         BlockState newState = world.getBlockState(newPos);
         if (!newState.canBeReplaced()) {
            newPos = pos.relative(offsetDirection.getOpposite());
            newState = world.getBlockState(newPos);
         }

         if (!newState.canBeReplaced()) {
            return PlacementOffset.fail();
         }

         Direction facing = ray.getDirection();
         if (facing.getAxis() == Axis.Y) {
            return PlacementOffset.fail();
         }

         Vec3 look = player.getLookAngle();
         Vec3 cross = look.cross(new Vec3(facing.step()));
         boolean flipped = cross.y < 0.0;
         boolean upsideDown = offsetDirection == Direction.DOWN && !(Boolean)CRConfigs.server().semaphores.simplifiedPlacement.get();
         return PlacementOffset.success(
            newPos,
            x -> (BlockState)((BlockState)((BlockState)x.setValue(SemaphoreBlock.FLIPPED, flipped)).setValue(HorizontalDirectionalBlock.FACING, facing))
               .setValue(SemaphoreBlock.UPSIDE_DOWN, upsideDown)
         );
      }

      public void displayGhost(PlacementOffset offset) {
         if (offset.hasGhostState()) {
            GhostBlocks.getInstance()
               .showGhostState(this, (BlockState)offset.getTransform().apply((BlockState)offset.getGhostState().setValue(SemaphoreBlock.FULL, true)))
               .at(offset.getBlockPos())
               .breathingAlpha();
         }
      }
   }
}
