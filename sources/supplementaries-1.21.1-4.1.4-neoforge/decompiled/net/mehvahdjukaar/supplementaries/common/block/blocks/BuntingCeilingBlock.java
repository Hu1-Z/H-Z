package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.moonlight.api.block.IColored;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BuntingCeilingBlock extends Block implements IColored {
   protected static final VoxelShape SHAPE_Z = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
   protected static final VoxelShape SHAPE_X = MthUtils.rotateVoxelShape(SHAPE_Z, Direction.EAST);
   private static final MapCodec<BuntingWallBlock> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            DyeColor.CODEC.fieldOf("color").forGetter(BuntingWallBlock::getColor), Properties.CODEC.fieldOf("properties").forGetter(BlockBehaviour::properties)
         )
         .apply(i, BuntingWallBlock::new)
   );
   private static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
   private final DyeColor color;

   public BuntingCeilingBlock(DyeColor color, Properties properties) {
      super(properties);
      this.color = color;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(AXIS) == Axis.Z ? SHAPE_Z : SHAPE_X;
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockPos blockPos = pos.relative(Direction.UP);
      BlockState blockState = level.getBlockState(blockPos);
      return blockState.isFaceSturdy(level, blockPos, Direction.DOWN);
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      return direction.getOpposite() == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
   }

   @Nullable
   public DyeColor getColor() {
      return this.color;
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{AXIS});
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return rotation == Rotation.CLOCKWISE_180 ? state : (BlockState)state.cycle(AXIS);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
   }
}
