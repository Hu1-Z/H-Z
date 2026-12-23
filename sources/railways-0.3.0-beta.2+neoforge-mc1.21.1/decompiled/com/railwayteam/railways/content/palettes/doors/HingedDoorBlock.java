package com.railwayteam.railways.content.palettes.doors;

import com.railwayteam.railways.registry.CRBlockSetTypes;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class HingedDoorBlock extends DoorBlock implements IWrenchable {
   public static final BooleanProperty WINDOWED = BooleanProperty.create("windowed");

   public HingedDoorBlock(Properties properties) {
      super(CRBlockSetTypes.LOCOMETAL, properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WINDOWED, false));
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      BlockState super$updateShape = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
      DoubleBlockHalf doubleBlockHalf = (DoubleBlockHalf)state.getValue(HALF);
      if (direction.getAxis() == Axis.Y && doubleBlockHalf == DoubleBlockHalf.LOWER == (direction == Direction.UP)) {
         return neighborState.is(this) && neighborState.getValue(HALF) != doubleBlockHalf
            ? (BlockState)super$updateShape.setValue(WINDOWED, (Boolean)neighborState.getValue(WINDOWED))
            : Blocks.AIR.defaultBlockState();
      } else {
         return super$updateShape;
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

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{WINDOWED}));
   }
}
