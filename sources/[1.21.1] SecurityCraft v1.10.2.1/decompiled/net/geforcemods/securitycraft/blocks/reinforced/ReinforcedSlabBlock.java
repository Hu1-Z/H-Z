package net.geforcemods.securitycraft.blocks.reinforced;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ReinforcedSlabBlock extends BaseReinforcedBlock implements SimpleWaterloggedBlock {
   public static final EnumProperty<SlabType> TYPE = BlockStateProperties.SLAB_TYPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape BOTTOM_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   protected static final VoxelShape TOP_SHAPE = Block.box(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);

   public ReinforcedSlabBlock(Properties properties, Block vB) {
      this(properties, () -> vB);
   }

   public ReinforcedSlabBlock(Properties properties, Supplier<? extends Block> vB) {
      super(properties, vB);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(TYPE, SlabType.BOTTOM)).setValue(WATERLOGGED, false));
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return state.getValue(TYPE) != SlabType.DOUBLE;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TYPE, WATERLOGGED});
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return switch ((SlabType)state.getValue(TYPE)) {
         case DOUBLE -> Shapes.block();
         case TOP -> TOP_SHAPE;
         default -> BOTTOM_SHAPE;
      };
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      BlockState state = level.getBlockState(pos);
      BlockEntity be = level.getBlockEntity(pos);
      if (state.getBlock() == this) {
         if (be instanceof IOwnable ownable && !ownable.isOwnedBy(ctx.getPlayer())) {
            PlayerUtils.sendMessageToPlayer(
               ctx.getPlayer(),
               Utils.localize("messages.securitycraft:reinforcedSlab"),
               Utils.localize("messages.securitycraft:reinforcedSlab.cannotDoubleSlab"),
               ChatFormatting.RED
            );
            return state;
         } else {
            return (BlockState)((BlockState)state.setValue(TYPE, SlabType.DOUBLE)).setValue(WATERLOGGED, false);
         }
      } else {
         FluidState fluidState = ctx.getLevel().getFluidState(pos);
         BlockState stateToSet = (BlockState)((BlockState)this.defaultBlockState().setValue(TYPE, SlabType.BOTTOM))
            .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
         Direction dir = ctx.getClickedFace();
         return dir == Direction.DOWN || dir != Direction.UP && !(ctx.getClickLocation().y - pos.getY() <= 0.5)
            ? (BlockState)stateToSet.setValue(TYPE, SlabType.TOP)
            : stateToSet;
      }
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
      ItemStack stack = ctx.getItemInHand();
      SlabType type = (SlabType)state.getValue(TYPE);
      if (type == SlabType.DOUBLE || stack.getItem() != this.asItem()) {
         return false;
      } else if (ctx.replacingClickedOnBlock()) {
         boolean clickedUpperHalf = ctx.getClickLocation().y - ctx.getClickedPos().getY() > 0.5;
         Direction dir = ctx.getClickedFace();
         return type == SlabType.BOTTOM
            ? dir == Direction.UP || clickedUpperHalf && dir.getAxis().isHorizontal()
            : dir == Direction.DOWN || !clickedUpperHalf && dir.getAxis().isHorizontal();
      } else {
         return true;
      }
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
      return state.getValue(TYPE) != SlabType.DOUBLE && super.placeLiquid(level, pos, state, fluidState);
   }

   public boolean canPlaceLiquid(Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return state.getValue(TYPE) != SlabType.DOUBLE && super.canPlaceLiquid(player, level, pos, state, fluid);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public boolean isPathfindable(BlockState state, PathComputationType type) {
      return switch (type) {
         case LAND -> false;
         case WATER -> state.getFluidState().is(FluidTags.WATER);
         case AIR -> false;
         default -> false;
      };
   }
}
