package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.mehvahdjukaar.moonlight.api.block.ILightable.FireSoundType;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.mehvahdjukaar.supplementaries.common.block.tiles.TrappedPresentBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class TrappedPresentBlock extends AbstractPresentBlock implements ILightable {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty ON_COOLDOWN = BlockStateProperties.TRIGGERED;
   public static final int DETONATE_EVENT = 0;

   public TrappedPresentBlock(DyeColor color, Properties properties) {
      super(color, properties);
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, Direction.NORTH)).setValue(ON_COOLDOWN, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, ON_COOLDOWN});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new TrappedPresentBlockTile(pPos, pState);
   }

   public boolean triggerEvent(BlockState pState, Level pLevel, BlockPos pPos, int pId, int pParam) {
      if (pId == 0 && (Boolean)pState.getValue(ON_COOLDOWN)) {
         if (pLevel.isClientSide) {
            RandomSource random = pLevel.random;
            double cx = pPos.getX() + 0.5;
            double cy = pPos.getY() + 0.5 + 0.4;
            double cz = pPos.getZ() + 0.5;

            for (int i = 0; i < 10; i++) {
               double speed = random.nextDouble() * 0.15 + 0.015;
               double py = cy + 0.02 + (random.nextDouble() - 0.5) * 0.3;
               double dx = random.nextGaussian() * 0.01;
               double dy = speed + random.nextGaussian() * 0.01;
               double dz = random.nextGaussian() * 0.01;
               pLevel.addParticle(ParticleTypes.CLOUD, cx, py, cz, dx, dy, dz);
            }

            ParticleUtil.spawnBreakParticles(PresentBlock.SHAPE_LID, pPos, pState, pLevel);
         }

         return true;
      } else {
         return super.triggerEvent(pState, pLevel, pPos, pId, pParam);
      }
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      super.tick(state, level, pos, random);
      if ((Boolean)state.getValue(ON_COOLDOWN)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(ON_COOLDOWN, false));
      }
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      super.neighborChanged(state, world, pos, block, fromPos, isMoving);
      boolean isPowered = world.hasNeighborSignal(pos);
      if (isPowered) {
         this.tryLightUp(null, state, pos, world, FireSoundType.FIRE_CHANGE);
      }
   }

   public boolean isLitUp(BlockState state, BlockGetter level, BlockPos pos) {
      return !(Boolean)state.getValue(PACKED);
   }

   public void setLitUp(BlockState blockState, LevelAccessor level, BlockPos pos, @Nullable Entity entity, boolean b) {
      if (level.getBlockEntity(pos) instanceof TrappedPresentBlockTile tile && level instanceof ServerLevel serverLevel) {
         tile.detonate(serverLevel, pos, blockState, null);
      }
   }

   public void playLightUpSound(LevelAccessor world, BlockPos pos, FireSoundType type) {
   }
}
