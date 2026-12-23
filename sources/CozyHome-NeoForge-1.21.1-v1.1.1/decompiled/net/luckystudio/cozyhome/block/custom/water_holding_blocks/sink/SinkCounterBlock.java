package net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SinkCounterBlock extends AbstractSinkBlock implements WaterHoldingBlock {
   public static final MapCodec<SinkCounterBlock> CODEC = simpleCodec(SinkCounterBlock::new);
   public static final VoxelShape COUNTER_TOP = Shapes.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);

   protected MapCodec<? extends SinkCounterBlock> codec() {
      return CODEC;
   }

   public SinkCounterBlock(Properties settings) {
      super(settings);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SinkBlockEntity(pos, state);
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShape(state);
   }

   private VoxelShape getShape(BlockState state) {
      Direction direction = (Direction)state.getValue(FACING);
      VoxelShape topShape = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);

      VoxelShape bottom = switch (direction) {
         case NORTH -> Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 14.0);
         case SOUTH -> Block.box(0.0, 0.0, 2.0, 16.0, 12.0, 16.0);
         case EAST -> Block.box(2.0, 0.0, 0.0, 16.0, 12.0, 16.0);
         case WEST -> Block.box(0.0, 0.0, 0.0, 14.0, 12.0, 16.0);
         default -> Shapes.empty();
      };
      VoxelShape baseShape = Shapes.or(topShape, bottom);
      VoxelShape holeShape = Block.box(3.0, 2.0, 3.0, 13.0, 16.0, 13.0);
      return Shapes.joinUnoptimized(baseShape, holeShape, BooleanOp.ONLY_FIRST);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(Component.translatable("tooltip.cozyhome.pulls_water_from").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.behind")));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.below")));
   }

   @Override
   public List<Direction> getDirectionsToPull(BlockState state) {
      List<Direction> directions = new ArrayList<>(super.getDirectionsToPull(state));
      directions.add(Direction.DOWN);
      return directions;
   }
}
