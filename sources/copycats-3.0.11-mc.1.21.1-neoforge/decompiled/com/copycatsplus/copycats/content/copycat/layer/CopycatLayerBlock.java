package com.copycatsplus.copycats.content.copycat.layer;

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
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
public class CopycatLayerBlock extends CCWaterloggedCopycatBlock implements SpecialBlockItemRequirement, IStateType {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;

   public CopycatLayerBlock(Properties pProperties) {
      super(pProperties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FACING, Direction.UP));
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

         Copycats.LOGGER.warn("Can't figure out where to place a layer! Please file an issue if you see this.");
         return state;
      } else {
         return (BlockState)stateForPlacement.setValue(FACING, context.getNearestLookingDirection().getOpposite());
      }
   }

   public boolean canBeReplaced(@NotNull BlockState pState, BlockPlaceContext pUseContext) {
      ItemStack itemstack = pUseContext.getItemInHand();
      if (!itemstack.is(this.asItem())) {
         return false;
      } else {
         return pState.getValue(LAYERS) == 8 ? false : pState.getValue(FACING) == pUseContext.getClickedFace();
      }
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
   public BlockState transform(BlockState state, StructureTransform transform) {
      return (BlockState)state.setValue(FACING, BlockUtils.transformFacing(transform, (Direction)state.getValue(FACING)));
   }

   public boolean isPathfindable(@NotNull BlockState pState, @NotNull PathComputationType pType) {
      return switch (pType) {
         case LAND -> pState.getValue(LAYERS) < 5 && ((Direction)pState.getValue(FACING)).equals(Direction.UP);
         default -> false;
      };
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
      super.createBlockStateDefinition(pBuilder.add(new Property[]{FACING}).add(new Property[]{LAYERS}));
   }

   @NotNull
   public VoxelShape getShape(BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
      return CCShapes.LAYER.get(pState.getValue(FACING)).get(pState.getValue(LAYERS)).toShape();
   }

   public boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      return ICopycatBlock.hidesNeighborFace(level, pos, state, neighborState, dir);
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getValue(LAYERS) == 8 ? 0.2F : 1.0F;
   }
}
