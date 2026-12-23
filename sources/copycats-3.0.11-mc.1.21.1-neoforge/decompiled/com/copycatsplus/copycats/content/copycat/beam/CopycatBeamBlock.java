package com.copycatsplus.copycats.content.copycat.beam;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.CCShapes;
import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.IStateType;
import com.copycatsplus.copycats.utility.InteractionUtils;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.foundation.placement.PoleHelper;
import java.util.function.Predicate;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.placement.PlacementHelpers;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatBeamBlock extends CCWaterloggedCopycatBlock implements IStateType {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;
   private static final int placementHelperId = PlacementHelpers.register(new CopycatBeamBlock.PlacementHelper());

   public CopycatBeamBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(AXIS, Axis.Y));
   }

   @Override
   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return InteractionUtils.sequentialItem(
         () -> InteractionUtils.usePlacementHelper(placementHelperId, stack, state, level, pos, player, hand, hitResult),
         () -> super.useItemOn(stack, state, level, pos, player, hand, hitResult)
      );
   }

   public boolean isPathfindable(@NotNull BlockState pState, @NotNull PathComputationType pType) {
      return switch (pType) {
         case LAND -> ((Axis)pState.getValue(AXIS)).isHorizontal();
         default -> false;
      };
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState stateForPlacement = super.getStateForPlacement(context);
      if (stateForPlacement == null) {
         return null;
      }

      Axis axis = context.getNearestLookingDirection().getAxis();
      return (BlockState)stateForPlacement.setValue(AXIS, axis);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{AXIS}));
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
      return CCShapes.BEAM.get(pState.getValue(AXIS)).toShape();
   }

   @Override
   public BlockState transform(BlockState state, StructureTransform transform) {
      if (transform.rotationAxis != null) {
         state = (BlockState)state.setValue(AXIS, transform.rotateAxis((Axis)state.getValue(AXIS)));
      }

      return state;
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }

   @MethodsReturnNonnullByDefault
   private static class PlacementHelper extends PoleHelper<Axis> {
      private PlacementHelper() {
         super(CCBlocks.COPYCAT_BEAM::has, state -> (Axis)state.getValue(CopycatBeamBlock.AXIS), CopycatBeamBlock.AXIS);
      }

      public Predicate<ItemStack> getItemPredicate() {
         return i -> i.getItem() instanceof BlockItem && ((BlockItem)i.getItem()).getBlock() instanceof CopycatBeamBlock;
      }
   }
}
