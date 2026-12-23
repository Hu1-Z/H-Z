package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.TurnTableBlockTile;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.SableCompat;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class TurnTableBlock extends Block implements EntityBlock {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   public static final BooleanProperty INVERTED = BlockStateProperties.INVERTED;
   public static final BooleanProperty ROTATING = ModBlockProperties.ROTATING;
   public static final int ROTATE_EVENT = 0;

   public TurnTableBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.UP)).setValue(POWER, 0))
               .setValue(INVERTED, false))
            .setValue(ROTATING, false)
      );
   }

   private static Vec3 rotateY(Vec3 vec, float deg) {
      if (deg == 0.0F) {
         return vec;
      }

      if (vec == Vec3.ZERO) {
         return vec;
      }

      double x = vec.x;
      double y = vec.y;
      double z = vec.z;
      float angle = deg * (float) (Math.PI / 180.0);
      double s = Math.sin(angle);
      double c = Math.cos(angle);
      return new Vec3(x * c + z * s, y, z * c - x * s);
   }

   public static int getPeriod(BlockState state) {
      return getPeriod((Integer)state.getValue(POWER));
   }

   public static int getPeriod(int power) {
      return 60 - power * 4 + 4;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWER, INVERTED, ROTATING});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (this.updatePower(state, world, pos) && (Integer)world.getBlockState(pos).getValue(POWER) != 0) {
         this.tryRotate(world, pos);
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      Direction face = hitResult.getDirection();
      Direction myDir = (Direction)state.getValue(FACING);
      if (face != myDir && face != myDir.getOpposite()) {
         state = (BlockState)state.cycle(INVERTED);
         float f = state.getValue(INVERTED) ? 0.55F : 0.5F;
         level.playSound(player, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3F, f);
         level.setBlock(pos, state, 6);
         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   public boolean updatePower(BlockState state, Level world, BlockPos pos) {
      int bestNeighborSignal = world.getBestNeighborSignal(pos);
      int currentPower = (Integer)state.getValue(POWER);
      if (bestNeighborSignal != currentPower) {
         world.setBlock(pos, (BlockState)state.setValue(POWER, bestNeighborSignal), 6);
         return true;
      } else {
         return false;
      }
   }

   private void tryRotate(Level world, BlockPos pos) {
      if (world.getBlockEntity(pos) instanceof TurnTableBlockTile te) {
         te.startRotation();
      }
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
      super.neighborChanged(state, world, pos, neighborBlock, fromPos, moving);
      boolean powerChanged = this.updatePower(state, world, pos);
      if ((Integer)world.getBlockState(pos).getValue(POWER) != 0 && (powerChanged || fromPos.equals(pos.relative((Direction)state.getValue(FACING))))) {
         this.tryRotate(world, pos);
      }
   }

   public void stepOn(Level world, BlockPos pos, BlockState state, Entity e) {
      super.stepOn(world, pos, state, e);
      if (CommonConfigs.Redstone.TURN_TABLE_ROTATE_ENTITIES.get()) {
         if (e.onGround()) {
            if ((Integer)state.getValue(POWER) != 0 && state.getValue(FACING) == Direction.UP) {
               float period = getPeriod(state) + 1;
               float angleIncrement = 90.0F / period;
               float increment = state.getValue(INVERTED) ? angleIncrement : -1.0F * angleIncrement;
               Vec3 origin = pos.getBottomCenter();
               origin = SableCompat.projectOutOfSubLevel(world, origin);
               Vec3 oldPos = e.position();
               Vec3 oldOffset = oldPos.subtract(origin);
               Vec3 newOffset = rotateY(oldOffset, increment);
               Vec3 posDiff = origin.add(newOffset).subtract(oldPos);
               e.move(MoverType.SHULKER_BOX, posDiff);
               e.hurtMarked = true;
               if (e instanceof LivingEntity entity) {
                  if (e instanceof ServerPlayer player) {
                     Utils.awardAdvancement(player, Supplementaries.res("husbandry/turn_table"));
                  }

                  e.setOnGround(false);
                  float diff = e.getYHeadRot() - increment;
                  e.setYBodyRot(diff);
                  e.setYHeadRot(diff);
                  entity.yHeadRotO = entity.yHeadRot;
                  entity.setNoActionTime(20);
                  if (e instanceof Cat cat && cat.isOrderedToSit() && !world.isClientSide && world.getBlockEntity(pos) instanceof TurnTableBlockTile tile) {
                     int catTimer = tile.getCatTimer();
                     if (catTimer == 0) {
                        tile.setCat();
                        world.playSound(null, pos.getX() + 0.5, pos.getY() + 1.0F, pos.getZ() + 0.5, ModSounds.TOM.get(), SoundSource.BLOCKS, 0.85F, 1.0F);
                     }
                  }
               }

               e.yRotO = e.getYRot();
               e.setYRot(e.getYRot() - increment);
            }
         }
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new TurnTableBlockTile(pPos, pState);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
      return Utils.getTicker(pBlockEntityType, ModRegistry.TURN_TABLE_TILE.get(), TurnTableBlockTile::tick);
   }

   public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
      if (eventID == 0) {
         if (world.isClientSide && ClientConfigs.Blocks.TURN_TABLE_PARTICLES.get()) {
            Direction dir = (Direction)state.getValue(FACING);
            BlockPos front = pos.relative(dir);
            if ((Boolean)state.getValue(INVERTED)) {
               dir = dir.getOpposite();
            }

            world.addParticle(
               (ParticleOptions)ModParticles.ROTATION_TRAIL_EMITTER.get(),
               front.getX() + 0.5,
               front.getY() + 0.5,
               front.getZ() + 0.5,
               dir.get3DDataValue(),
               0.71,
               -1.0
            );
         }

         return true;
      } else {
         return super.triggerEvent(state, world, pos, eventID, eventParam);
      }
   }
}
