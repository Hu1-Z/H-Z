package com.railwayteam.railways.content.palettes.doors;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlockSetTypes;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IHaveBigOutline;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PalettesSlidingDoorBlock extends SlidingDoorBlock implements IWrenchable, IHaveBigOutline {
   public static final BooleanProperty WINDOWED = BooleanProperty.create("windowed");
   private final boolean folds;
   public final PalettesColor color;

   public static NonNullFunction<Properties, PalettesSlidingDoorBlock> create(boolean folds, PalettesColor color) {
      return p -> new PalettesSlidingDoorBlock(p, folds, color);
   }

   public PalettesSlidingDoorBlock(Properties properties, boolean folds, PalettesColor color) {
      super(properties, CRBlockSetTypes.LOCOMETAL, folds);
      this.folds = folds;
      this.color = color;
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(VISIBLE, true)).setValue(WINDOWED, false));
   }

   public boolean isFoldingDoor() {
      return this.folds;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{WINDOWED}));
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if (!(Boolean)state.getValue(OPEN) && (Boolean)state.getValue(VISIBLE)) {
         return super.getShape(state, level, pos, context);
      }

      Direction direction = (Direction)state.getValue(FACING);
      boolean hinge = state.getValue(HINGE) == DoorHingeSide.RIGHT;
      return SlidingDoorShapes.get(direction, hinge, this.isFoldingDoor());
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return state.getValue(HALF) == DoubleBlockHalf.LOWER || level.getBlockState(pos.below()).is(this);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.getShape(state, level, pos, CollisionContext.empty());
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      BlockState blockState = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
      if (blockState.isAir()) {
         return blockState;
      }

      DoubleBlockHalf doubleblockhalf = (DoubleBlockHalf)blockState.getValue(HALF);
      if (direction.getAxis() == Axis.Y && doubleblockhalf == DoubleBlockHalf.LOWER == (direction == Direction.UP)) {
         if (!neighborState.is(this) || neighborState.getValue(HALF) == doubleblockhalf) {
            return Blocks.AIR.defaultBlockState();
         }

         blockState = (BlockState)((BlockState)blockState.setValue(VISIBLE, (Boolean)neighborState.getValue(VISIBLE)))
            .setValue(WINDOWED, (Boolean)neighborState.getValue(WINDOWED));
      }

      return blockState;
   }

   public void setOpen(@Nullable Entity entity, Level level, BlockState state, BlockPos pos, boolean open) {
      if (state.is(this)) {
         if ((Boolean)state.getValue(OPEN) != open) {
            BlockState changedState = (BlockState)state.setValue(OPEN, open);
            if (open) {
               changedState = (BlockState)changedState.setValue(VISIBLE, false);
            }

            level.setBlock(pos, changedState, 10);
         }
      }
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState newState = (BlockState)state.cycle(WINDOWED);
      world.setBlock(pos, newState, 3);
      return InteractionResult.SUCCESS;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return EntityUtils.isHolding(player, AllItems.WRENCH::isIn) ? InteractionResult.PASS : super.useWithoutItem(state, level, pos, player, hit);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return state.getValue(HALF) == DoubleBlockHalf.UPPER ? null : ((BlockEntityType)CRBlockEntities.PALETTES_SLIDING_DOOR.get()).create(pos, state);
   }

   public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
      if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         Level level = context.getLevel();
         BlockPos posBelow = context.getClickedPos().below();
         return super.onSneakWrenched(
            level.getBlockState(posBelow),
            new UseOnContext(
               level,
               context.getPlayer(),
               context.getHand(),
               context.getItemInHand(),
               new BlockHitResult(context.getClickLocation().add(0.0, -1.0, 0.0), context.getClickedFace(), posBelow, context.isInside())
            )
         );
      } else {
         return super.onSneakWrenched(state, context);
      }
   }

   public RenderShape getRenderShape(BlockState state) {
      return state.getValue(VISIBLE) ? RenderShape.MODEL : RenderShape.ENTITYBLOCK_ANIMATED;
   }
}
