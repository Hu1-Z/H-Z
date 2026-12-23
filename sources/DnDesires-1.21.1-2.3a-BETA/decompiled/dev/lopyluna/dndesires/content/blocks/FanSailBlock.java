package dev.lopyluna.dndesires.content.blocks;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class FanSailBlock extends WrenchableDirectionalBlock {
   private static final int placementHelperId = PlacementHelpers.register(new FanSailBlock.PlacementHelper());

   @NotNull
   public static FanSailBlock sail(Properties properties) {
      return new FanSailBlock(properties);
   }

   protected FanSailBlock(Properties properties) {
      super(properties);
   }

   @NotNull
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      IPlacementHelper placementHelper = PlacementHelpers.get(placementHelperId);
      if (!player.isShiftKeyDown() && player.mayBuild() && placementHelper.matchesItem(stack)) {
         placementHelper.getOffset(player, level, state, pos, hitResult).placeInWorld(level, (BlockItem)stack.getItem(), player, hand, hitResult);
         return ItemInteractionResult.SUCCESS;
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      assert state != null;
      return (BlockState)state.setValue(FACING, ((Direction)state.getValue(FACING)).getOpposite());
   }

   @NotNull
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return AllShapes.SAIL.get((Direction)state.getValue(FACING));
   }

   @NotNull
   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getShape(state, level, pos, context);
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      super.fallOn(level, state, pos, entity, 0.0F);
   }

   public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
      this.bounce(entity);
   }

   private void bounce(Entity entity) {
      Vec3 Vector3d = entity.getDeltaMovement();
      if (Vector3d.y < 0.0) {
         double d0 = entity instanceof LivingEntity ? 1.5 : 1.2;
         entity.setDeltaMovement(Vector3d.x, -Vector3d.y * 0.26F * d0, Vector3d.z);
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @MethodsReturnNonnullByDefault
   private static class PlacementHelper implements IPlacementHelper {
      public Predicate<ItemStack> getItemPredicate() {
         return i -> DesiresBlocks.SPLASHING_SAIL.isIn(i)
            || DesiresBlocks.HAUNTING_SAIL.isIn(i)
            || DesiresBlocks.SMOKING_SAIL.isIn(i)
            || DesiresBlocks.BLASTING_SAIL.isIn(i)
            || DesiresBlocks.SEETHING_SAIL.isIn(i)
            || DesiresBlocks.FREEZING_SAIL.isIn(i)
            || DesiresBlocks.SANDING_SAIL.isIn(i)
            || DesiresBlocks.DRAGON_BREATHING_SAIL.isIn(i)
            || AllBlocks.SAIL.isIn(i)
            || AllBlocks.SAIL_FRAME.isIn(i);
      }

      public Predicate<BlockState> getStatePredicate() {
         return s -> s.getBlock() instanceof FanSailBlock;
      }

      public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
         List<Direction> directions = IPlacementHelper.orderedByDistanceExceptAxis(
            pos, ray.getLocation(), ((Direction)state.getValue(FanSailBlock.FACING)).getAxis(), dir -> world.getBlockState(pos.relative(dir)).canBeReplaced()
         );
         return directions.isEmpty()
            ? PlacementOffset.fail()
            : PlacementOffset.success(
               pos.relative(directions.getFirst()), s -> (BlockState)s.setValue(DirectionalBlock.FACING, (Direction)state.getValue(DirectionalBlock.FACING))
            );
      }
   }
}
