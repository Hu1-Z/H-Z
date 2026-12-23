package snownee.snow.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import snownee.kiwi.util.NotNullByDefault;
import snownee.snow.CoreModule;
import snownee.snow.Hooks;

@NotNullByDefault
public class SnowFenceBlock extends FenceBlock implements WaterLoggableSnowVariant, OptionalLayerSnowVariant {
   public SnowFenceBlock(Properties properties) {
      super(properties);
      this.occlusionByIndex = this.makeShapes(2.0F, 1.0F, 16.0F, 6.0F, 15.49F);
   }

   public VoxelShape getCollisionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return ShapeCaches.get(
         ShapeCaches.COLLIDER, blockState, it -> super.getCollisionShape(it, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty())
      );
   }

   public VoxelShape getOcclusionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos) {
      return ShapeCaches.get(ShapeCaches.VISUAL, blockState, it -> {
         VoxelShape shape = super.getOcclusionShape(it, EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         return Shapes.or(shape, shape.move(0.0, 0.001, 0.0));
      });
   }

   public VoxelShape getShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return ShapeCaches.get(ShapeCaches.OUTLINE, blockState, it -> super.getShape(it, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()));
   }

   public void randomTick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource random) {
      Hooks.randomTick(state, worldIn, pos, random);
   }

   public String getDescriptionId() {
      return CoreModule.FENCE.is(this) ? super.getDescriptionId() : ((Block)CoreModule.FENCE.get()).getDescriptionId();
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPTIONAL_LAYERS});
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState thatState, LevelAccessor level, BlockPos pos, BlockPos thatPos) {
      state = super.updateShape(state, direction, thatState, level, pos, thatPos);
      if (!Hooks.canSnowSurvive(level, pos)) {
         state = (BlockState)state.setValue(OPTIONAL_LAYERS, 0);
      }

      return state;
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return Hooks.canBeReplaced(state, context);
   }
}
