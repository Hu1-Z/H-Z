package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.collect.Maps;
import java.util.Map;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.EndermanSkullBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class EndermanSkullWallBlock extends WallSkullBlock {
   public static final BooleanProperty WATCHED = ModBlockProperties.WATCHED;
   private static final Map<Direction, VoxelShape> AABBS_ANGERY = Maps.newEnumMap(
      Map.of(
         Direction.NORTH,
         Block.box(4.0, 4.0, 8.0, 12.0, 18.0, 16.0),
         Direction.SOUTH,
         Block.box(4.0, 4.0, 0.0, 12.0, 18.0, 8.0),
         Direction.EAST,
         Block.box(0.0, 4.0, 4.0, 8.0, 18.0, 12.0),
         Direction.WEST,
         Block.box(8.0, 4.0, 4.0, 16.0, 18.0, 12.0)
      )
   );

   public EndermanSkullWallBlock(Properties properties) {
      super(EndermanSkullBlock.TYPE, properties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(WATCHED, false)).setValue(EndermanSkullBlock.POWER, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{WATCHED});
      builder.add(new Property[]{EndermanSkullBlock.POWER});
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(WATCHED) ? AABBS_ANGERY.get(state.getValue(FACING)) : super.getShape(state, level, pos, context);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
      return Utils.getTicker(type, ModRegistry.ENDERMAN_SKULL_TILE.get(), EndermanSkullBlockTile::tick);
   }

   public boolean isSignalSource(@NotNull BlockState state) {
      return true;
   }

   public int getSignal(BlockState blockState, @NotNull BlockGetter blockAccess, @NotNull BlockPos pos, @NotNull Direction side) {
      return (Integer)blockState.getValue(EndermanSkullBlock.POWER);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new EndermanSkullBlockTile(pos, state);
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(WATCHED)) {
         ParticleUtil.spawnParticleOnBlockShape(
            level, pos, ParticleTypes.PORTAL, UniformInt.of(1, 1 + (Integer)state.getValue(EndermanSkullBlock.POWER) / 2), 0.5F
         );
      }
   }
}
