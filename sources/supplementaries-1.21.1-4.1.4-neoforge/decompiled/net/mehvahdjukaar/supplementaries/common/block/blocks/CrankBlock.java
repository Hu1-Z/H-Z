package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.EnumMap;
import java.util.function.BiConsumer;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CrankBlock extends WaterBlock {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   protected static final EnumMap<Direction, VoxelShape> SHAPES = MthUtils.getAllRotatedVoxelShapes(Block.box(2.0, 2.0, 11.0, 14.0, 14.0, 16.0));
   private static final int SMOKE_EVENT = 0;

   public CrankBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(POWER, 0))
            .setValue(FACING, Direction.NORTH)
      );
   }

   private static void addParticle(BlockState stateIn, Level worldIn, BlockPos pos, ParticleOptions particle) {
      Direction direction = ((Direction)stateIn.getValue(FACING)).getOpposite();
      double x = pos.getX() + 0.5 + 0.1 * direction.getStepX() + 0.2 * direction.getStepX();
      double y = pos.getY() + 0.5 + 0.1 * direction.getStepY() + 0.2 * direction.getStepY();
      double z = pos.getZ() + 0.5 + 0.1 * direction.getStepZ() + 0.2 * direction.getStepZ();
      worldIn.addParticle(particle, x, y, z, 0.0, 0.0, 0.0);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      return facing.getOpposite() == stateIn.getValue(FACING) && !stateIn.canSurvive(worldIn, currentPos) ? Blocks.AIR.defaultBlockState() : stateIn;
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      Direction direction = (Direction)state.getValue(FACING);
      BlockPos blockpos = pos.relative(direction.getOpposite());
      BlockState blockstate = worldIn.getBlockState(blockpos);
      return direction != Direction.UP && direction != Direction.DOWN
         ? blockstate.isFaceSturdy(worldIn, blockpos, direction)
         : canSupportCenter(worldIn, blockpos, direction);
   }

   public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
      if (id == 0) {
         if (level.isClientSide) {
            addParticle(state, level, pos, ParticleTypes.SMOKE);
         }

         return true;
      } else {
         return super.triggerEvent(state, level, pos, id, param);
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (!level.isClientSide) {
         level.blockEvent(pos, this, 0, 0);
         boolean ccw = player.isShiftKeyDown();
         this.turn(state, level, pos, ccw, player);
         Direction dir = ((Direction)state.getValue(FACING)).getOpposite();
         if (dir.getAxis() != Axis.Y) {
            BlockPos behind = pos.relative(dir);
            BlockState backState = level.getBlockState(behind);
            if (backState.getBlock() instanceof PulleyBlock pulley && dir.getAxis() == backState.getValue(PulleyBlock.AXIS)) {
               if (pulley.canRotateAnalog(backState, level, behind, dir)) {
                  boolean extending = ccw != (dir.getAxisDirection() == AxisDirection.NEGATIVE);
                  pulley.windByCrank(backState, level, behind, dir, extending);
               } else {
                  pulley.windPulley(backState, behind, level, ccw ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90, dir);
               }
            }
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
      if (explosion.canTriggerBlocks()) {
         this.turn(state, level, pos, true, null);
      }

      super.onExplosionHit(state, level, pos, explosion, dropConsumer);
   }

   public void turn(BlockState state, Level level, BlockPos pos, boolean ccw, @Nullable Player player) {
      int newPower = (16 + (Integer)state.getValue(POWER) + (ccw ? -1 : 1)) % 16;
      state = (BlockState)state.setValue(POWER, newPower);
      level.setBlock(pos, state, 3);
      this.updateNeighbors(state, level, pos);
      float f = 0.55F + ((Integer)state.getValue(POWER)).intValue() * 0.04F;
      level.playSound(null, pos, ModSounds.CRANK.get(), SoundSource.BLOCKS, 0.5F, f);
      level.gameEvent(player, newPower == 0 ? GameEvent.BLOCK_DEACTIVATE : GameEvent.BLOCK_ACTIVATE, pos);
   }

   private void updateNeighbors(BlockState state, Level level, BlockPos pos) {
      level.updateNeighborsAt(pos, this);
      level.updateNeighborsAt(pos.relative(((Direction)state.getValue(FACING)).getOpposite()), this);
   }

   public int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
      return (Integer)blockState.getValue(POWER);
   }

   public int getDirectSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
      return blockState.getValue(FACING) == side ? (Integer)blockState.getValue(POWER) : 0;
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!isMoving && !state.is(newState.getBlock())) {
         if ((Integer)state.getValue(POWER) != 0) {
            this.updateNeighbors(state, worldIn, pos);
         }

         super.onRemove(state, worldIn, pos, newState, isMoving);
      }
   }

   public boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      if ((Integer)stateIn.getValue(POWER) > 0 && rand.nextFloat() < 0.25F) {
         addParticle(stateIn, worldIn, pos, new DustParticleOptions(DustParticleOptions.REDSTONE_PARTICLE_COLOR, 0.5F));
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWER, WATERLOGGED});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      BlockState blockstate = this.defaultBlockState();
      LevelReader level = context.getLevel();
      BlockPos blockpos = context.getClickedPos();
      Direction[] directions = context.getNearestLookingDirections();

      for (Direction direction : directions) {
         Direction direction1 = direction.getOpposite();
         blockstate = (BlockState)blockstate.setValue(FACING, direction1);
         if (blockstate.canSurvive(level, blockpos)) {
            return (BlockState)blockstate.setValue(WATERLOGGED, flag);
         }
      }

      return null;
   }
}
