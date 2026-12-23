package com.copycatsplus.copycats.content.copycat.vertical_slice;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.CCShapes;
import com.copycatsplus.copycats.Copycats;
import com.copycatsplus.copycats.foundation.copycat.CCWaterloggedCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.IStateType;
import com.copycatsplus.copycats.utility.BlockUtils;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatVerticalSliceBlock extends CCWaterloggedCopycatBlock implements SpecialBlockItemRequirement, IStateType {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
   private static final Map<Pair<Integer, Integer>, Direction> VERTICAL_POSITION_MAP = new HashMap<>();
   private static final Map<Pair<Direction, Integer>, Direction> HORIZONTAL_POSITION_MAP = new HashMap<>();

   public CopycatVerticalSliceBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(LAYERS, 1));
   }

   public boolean isPathfindable(@NotNull BlockState pState, @NotNull PathComputationType pType) {
      return false;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState stateForPlacement = super.getStateForPlacement(context);
      if (stateForPlacement == null) {
         return null;
      }

      BlockPos blockPos = context.getClickedPos();
      BlockState state = context.getLevel().getBlockState(blockPos);
      if (state.is(this)) {
         if ((Integer)state.getValue(LAYERS) < 8) {
            return (BlockState)state.cycle(LAYERS);
         }

         Copycats.LOGGER.warn("Can't figure out where to place a slice! Please file an issue if you see this.");
         return state;
      } else {
         int xOffset = context.getClickLocation().x - context.getClickedPos().getX() > 0.5 ? 1 : -1;
         int zOffset = context.getClickLocation().z - context.getClickedPos().getZ() > 0.5 ? 1 : -1;
         return context.getClickedFace().getAxis() == Axis.Y
            ? (BlockState)stateForPlacement.setValue(FACING, VERTICAL_POSITION_MAP.get(Pair.of(xOffset, zOffset)))
            : (BlockState)stateForPlacement.setValue(
               FACING, HORIZONTAL_POSITION_MAP.get(Pair.of(context.getClickedFace(), context.getClickedFace().getAxis() == Axis.X ? zOffset : xOffset))
            );
      }
   }

   public boolean canBeReplaced(@NotNull BlockState pState, BlockPlaceContext pUseContext) {
      ItemStack itemstack = pUseContext.getItemInHand();
      if (!itemstack.is(this.asItem())) {
         return false;
      }

      if ((Integer)pState.getValue(LAYERS) == 8) {
         return false;
      }

      Direction facing = (Direction)pState.getValue(FACING);
      return pUseContext.getClickedFace() == facing.getOpposite() || pUseContext.getClickedFace() == facing.getClockWise();
   }

   @Override
   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      if ((Integer)state.getValue(LAYERS) <= 1) {
         return super.onSneakWrenched(state, context);
      }

      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Player player = context.getPlayer();
      if (world instanceof ServerLevel serverLevel) {
         if (player != null && !player.isCreative()) {
            for (ItemStack drop : Block.getDrops(
               (BlockState)state.setValue(LAYERS, 1), serverLevel, pos, world.getBlockEntity(pos), player, context.getItemInHand()
            )) {
               player.getInventory().placeItemBackInInventory(drop);
            }
         }

         BlockPos up = pos.relative(Direction.UP);
         world.setBlockAndUpdate(
            pos, ((BlockState)state.setValue(LAYERS, (Integer)state.getValue(LAYERS) - 1)).updateShape(Direction.UP, world.getBlockState(up), world, pos, up)
         );
         IWrenchable.playRemoveSound(world, pos);
      }

      return InteractionResult.SUCCESS;
   }

   public ItemRequirement getRequiredItems(BlockState state, BlockEntity blockEntity) {
      return ICopycatBlock.getRequiredItemsForLayer(state, LAYERS);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{FACING, LAYERS}));
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
      return CCShapes.VERTICAL_SLICE.get(pState.getValue(FACING)).get(pState.getValue(LAYERS)).toShape();
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }

   @Override
   public BlockState transform(BlockState state, StructureTransform transform) {
      return BlockUtils.transformStepLikeVertical(state, transform, CCBlocks.COPYCAT_SLICE.getDefaultState());
   }

   static {
      for (Direction main : Iterate.horizontalDirections) {
         Direction cross = main.getCounterClockWise();
         int mainOffset = main.getAxisDirection().getStep();
         int crossOffset = cross.getAxisDirection().getStep();
         if (main.getAxis() == Axis.X) {
            VERTICAL_POSITION_MAP.put(Pair.of(mainOffset, crossOffset), main);
         } else {
            VERTICAL_POSITION_MAP.put(Pair.of(crossOffset, mainOffset), main);
         }

         HORIZONTAL_POSITION_MAP.put(Pair.of(main.getOpposite(), crossOffset), main);
         HORIZONTAL_POSITION_MAP.put(Pair.of(cross.getOpposite(), mainOffset), main);
      }
   }
}
