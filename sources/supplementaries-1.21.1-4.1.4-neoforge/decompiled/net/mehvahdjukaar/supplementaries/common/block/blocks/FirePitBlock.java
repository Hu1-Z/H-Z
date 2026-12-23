package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.common.block.IRopeConnection;
import net.mehvahdjukaar.supplementaries.integration.AmendmentsCompat;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FirePitBlock extends LightUpWaterBlock {
   public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
   protected static final VoxelShape SHAPE = Shapes.or(Block.box(2.0, 0.0, 2.0, 14.0, 2.0, 14.0), Block.box(0.0, 2.0, 0.0, 16.0, 5.0, 16.0));
   private final float fireDamage;

   public FirePitBlock(float fireDamage, Properties properties) {
      super(properties.lightLevel(state -> state.getValue(LIT) ? 15 : 0));
      this.fireDamage = fireDamage;
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false)).setValue(HANGING, false));
   }

   private static Direction getDir(BlockState state) {
      return state.getValue(HANGING) ? Direction.DOWN : Direction.UP;
   }

   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return this.isLitUp(state, level, pos) ? PathType.DAMAGE_FIRE : null;
   }

   @Nullable
   public PathType getAdjacentBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
      return this.isLitUp(state, level, pos) ? PathType.DAMAGE_FIRE : null;
   }

   @Override
   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (this.isLitUp(state, level, pos) && entity instanceof LivingEntity) {
         entity.hurt(level.damageSources().inFire(), this.fireDamage);
      }

      super.entityInside(state, level, pos, entity);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      if ((Boolean)state.getValue(HANGING) && CompatHandler.AMENDMENTS) {
         boolean canSurvive = IRopeConnection.isSupportingCeiling(pos.above(), level);
         if (AmendmentsCompat.maybeFall(canSurvive, state, pos, level)) {
            return true;
         }
      }

      return super.canSurvive(state, level, pos);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      return (BlockState)super.getStateForPlacement(context).setValue(HANGING, IRopeConnection.isSupportingCeiling(pos.above(), level));
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      stateIn = super.updateShape(stateIn, facing, facingState, level, currentPos, facingPos);
      if (facing == Direction.UP) {
         stateIn = (BlockState)stateIn.setValue(HANGING, IRopeConnection.isSupportingCeiling(currentPos.above(), level));
      }

      return getDir(stateIn).getOpposite() == facing && !stateIn.canSurvive(level, currentPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(stateIn, facing, facingState, level, currentPos, facingPos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (this.isLitUp(state, level, pos)) {
         if (random.nextInt(10) == 0) {
            level.playLocalSound(
               pos.getX() + 0.5,
               pos.getY() + 0.5,
               pos.getZ() + 0.5,
               SoundEvents.FIRE_AMBIENT,
               SoundSource.BLOCKS,
               1.0F + random.nextFloat(),
               random.nextFloat() * 0.7F + 0.6F,
               false
            );
         }

         for (int i = 0; i < 3; i++) {
            double x = pos.getX() + 0.5 + Mth.randomBetween(random, -0.25F, 0.25F);
            double y = pos.getY() + random.nextDouble() * 0.5 + 0.375;
            double z = pos.getZ() + 0.5 + Mth.randomBetween(random, -0.25F, 0.25F);
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{HANGING});
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return this.isLitUp(state, level, pos) ? 15 : 0;
   }
}
