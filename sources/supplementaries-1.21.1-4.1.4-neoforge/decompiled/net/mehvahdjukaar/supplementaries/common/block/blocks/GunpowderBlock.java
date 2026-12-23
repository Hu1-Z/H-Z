package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.mehvahdjukaar.moonlight.api.block.ILightable.FireSoundType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.TntBehavior;
import net.mehvahdjukaar.supplementaries.common.misc.explosion.GunpowderExplosion;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GunpowderBlock extends LightUpBlock {
   public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
   public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
   public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
   public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
   public static final IntegerProperty BURNING = ModBlockProperties.BURNING;
   private static final int LIGHT_UP_EVENT = 0;
   public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = Maps.newEnumMap(
      ImmutableMap.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST)
   );
   private static final VoxelShape SHAPE_DOT = Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 13.0);
   private static final Map<Direction, VoxelShape> SHAPES_FLOOR = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.NORTH,
         Block.box(3.0, 0.0, 0.0, 13.0, 1.0, 13.0),
         Direction.SOUTH,
         Block.box(3.0, 0.0, 3.0, 13.0, 1.0, 16.0),
         Direction.EAST,
         Block.box(3.0, 0.0, 3.0, 16.0, 1.0, 13.0),
         Direction.WEST,
         Block.box(0.0, 0.0, 3.0, 13.0, 1.0, 13.0)
      )
   );
   private static final Map<Direction, VoxelShape> SHAPES_UP = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.NORTH,
         Shapes.or(SHAPES_FLOOR.get(Direction.NORTH), Block.box(3.0, 0.0, 0.0, 13.0, 16.0, 1.0)),
         Direction.SOUTH,
         Shapes.or(SHAPES_FLOOR.get(Direction.SOUTH), Block.box(3.0, 0.0, 15.0, 13.0, 16.0, 16.0)),
         Direction.EAST,
         Shapes.or(SHAPES_FLOOR.get(Direction.EAST), Block.box(15.0, 0.0, 3.0, 16.0, 16.0, 13.0)),
         Direction.WEST,
         Shapes.or(SHAPES_FLOOR.get(Direction.WEST), Block.box(0.0, 0.0, 3.0, 1.0, 16.0, 13.0))
      )
   );
   private final Map<BlockState, VoxelShape> SHAPES_CACHE;
   private final BlockState crossState;

   public GunpowderBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(NORTH, RedstoneSide.NONE))
                     .setValue(EAST, RedstoneSide.NONE))
                  .setValue(SOUTH, RedstoneSide.NONE))
               .setValue(WEST, RedstoneSide.NONE))
            .setValue(BURNING, 0)
      );
      this.crossState = (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(NORTH, RedstoneSide.SIDE))
                  .setValue(EAST, RedstoneSide.SIDE))
               .setValue(SOUTH, RedstoneSide.SIDE))
            .setValue(WEST, RedstoneSide.SIDE))
         .setValue(BURNING, 0);
      Builder<BlockState, VoxelShape> builder = ImmutableMap.builder();
      UnmodifiableIterator var3 = this.getStateDefinition().getPossibleStates().iterator();

      while (var3.hasNext()) {
         BlockState blockstate = (BlockState)var3.next();
         if ((Integer)blockstate.getValue(BURNING) == 0) {
            builder.put(blockstate, this.calculateVoxelShape(blockstate));
         }
      }

      this.SHAPES_CACHE = builder.build();
   }

   private static int getDelay() {
      return CommonConfigs.Tweaks.GUNPOWDER_BURN_SPEED.get();
   }

   private static int getSpreadAge() {
      return CommonConfigs.Tweaks.GUNPOWDER_SPREAD_AGE.get();
   }

   private static boolean isCross(BlockState state) {
      return ((RedstoneSide)state.getValue(NORTH)).isConnected()
         && ((RedstoneSide)state.getValue(SOUTH)).isConnected()
         && ((RedstoneSide)state.getValue(EAST)).isConnected()
         && ((RedstoneSide)state.getValue(WEST)).isConnected();
   }

   private static boolean isDot(BlockState state) {
      return !((RedstoneSide)state.getValue(NORTH)).isConnected()
         && !((RedstoneSide)state.getValue(SOUTH)).isConnected()
         && !((RedstoneSide)state.getValue(EAST)).isConnected()
         && !((RedstoneSide)state.getValue(WEST)).isConnected();
   }

   @Deprecated(forRemoval = true)
   public static void createMiniExplosion(Level world, BlockPos pos, boolean alwaysFire) {
      if (world instanceof ServerLevel sl) {
         GunpowderExplosion.explode(sl, pos);
      }
   }

   public static boolean canBlockLightMeOnFire(BlockState state, BlockGetter level, BlockPos pos) {
      Block b = state.getBlock();
      if (state.is(ModTags.LIGHTS_GUNPOWDER)) {
         if (state.getBlock() instanceof ILightable l) {
            return l.isLitUp(state, level, pos);
         } else {
            return state.hasProperty(BlockStateProperties.LIT) ? (Boolean)state.getValue(BlockStateProperties.LIT) : true;
         }
      } else {
         return b instanceof TorchBlock && !(b instanceof RedstoneTorchBlock);
      }
   }

   public static boolean canBlockLightMeOnFire(LevelAccessor world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      return canBlockLightMeOnFire(state, world, pos);
   }

   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{NORTH, EAST, SOUTH, WEST, BURNING});
   }

   private VoxelShape calculateVoxelShape(BlockState state) {
      VoxelShape voxelshape = SHAPE_DOT;

      for (Direction direction : Plane.HORIZONTAL) {
         RedstoneSide redstoneside = (RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
         if (redstoneside == RedstoneSide.SIDE) {
            voxelshape = Shapes.or(voxelshape, SHAPES_FLOOR.get(direction));
         } else if (redstoneside == RedstoneSide.UP) {
            voxelshape = Shapes.or(voxelshape, SHAPES_UP.get(direction));
         }
      }

      return voxelshape;
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.SHAPES_CACHE.get(state.setValue(BURNING, 0));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.getConnectionState(context.getLevel(), this.crossState, context.getClickedPos());
   }

   private BlockState getConnectionState(BlockGetter world, BlockState state, BlockPos pos) {
      boolean isDot = isDot(state);
      state = this.getMissingConnections(world, (BlockState)this.defaultBlockState().setValue(BURNING, (Integer)state.getValue(BURNING)), pos);
      if (!isDot || !isDot(state)) {
         boolean northConnected = ((RedstoneSide)state.getValue(NORTH)).isConnected();
         boolean southConnected = ((RedstoneSide)state.getValue(SOUTH)).isConnected();
         boolean eastConnected = ((RedstoneSide)state.getValue(EAST)).isConnected();
         boolean westConnected = ((RedstoneSide)state.getValue(WEST)).isConnected();
         boolean noXAxis = !northConnected && !southConnected;
         boolean noZAxis = !eastConnected && !westConnected;
         if (!westConnected && noXAxis) {
            state = (BlockState)state.setValue(WEST, RedstoneSide.SIDE);
         }

         if (!eastConnected && noXAxis) {
            state = (BlockState)state.setValue(EAST, RedstoneSide.SIDE);
         }

         if (!northConnected && noZAxis) {
            state = (BlockState)state.setValue(NORTH, RedstoneSide.SIDE);
         }

         if (!southConnected && noZAxis) {
            state = (BlockState)state.setValue(SOUTH, RedstoneSide.SIDE);
         }
      }

      return state;
   }

   private BlockState getMissingConnections(BlockGetter world, BlockState state, BlockPos pos) {
      boolean canClimbUp = !world.getBlockState(pos.above()).isRedstoneConductor(world, pos);

      for (Direction direction : Plane.HORIZONTAL) {
         if (!((RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected()) {
            RedstoneSide redstoneside = this.getConnectingSide(world, pos, direction, canClimbUp);
            state = (BlockState)state.setValue((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneside);
         }
      }

      return state;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor world, BlockPos pos, BlockPos otherPos) {
      BlockState newState;
      if (direction == Direction.DOWN) {
         newState = this.canSurvive(state, world, pos) ? state : Blocks.AIR.defaultBlockState();
      } else if (direction == Direction.UP) {
         newState = this.getConnectionState(world, state, pos);
      } else {
         RedstoneSide redstoneside = this.getConnectingSide(world, pos, direction);
         newState = redstoneside.isConnected() == ((RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected()
               && !isCross(state)
            ? (BlockState)state.setValue((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneside)
            : this.getConnectionState(
               world,
               (BlockState)((BlockState)this.crossState.setValue(BURNING, (Integer)state.getValue(BURNING)))
                  .setValue((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneside),
               pos
            );
      }

      return newState;
   }

   public void updateIndirectNeighbourShapes(BlockState state, LevelAccessor world, BlockPos pos, int var1, int var2) {
      MutableBlockPos mutable = new MutableBlockPos();

      for (Direction direction : Plane.HORIZONTAL) {
         RedstoneSide redstoneside = (RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
         if (redstoneside != RedstoneSide.NONE && !world.getBlockState(mutable.setWithOffset(pos, direction)).is(this)) {
            mutable.move(Direction.DOWN);
            BlockState downState = world.getBlockState(mutable);
            if (!downState.is(Blocks.OBSERVER)) {
               BlockPos blockpos = mutable.relative(direction.getOpposite());
               BlockState blockstate1 = downState.updateShape(direction.getOpposite(), world.getBlockState(blockpos), world, mutable, blockpos);
               updateOrDestroy(downState, blockstate1, world, mutable, var1, var2);
            }

            mutable.setWithOffset(pos, direction).move(Direction.UP);
            BlockState upState = world.getBlockState(mutable);
            if (!upState.is(Blocks.OBSERVER)) {
               BlockPos pos1 = mutable.relative(direction.getOpposite());
               BlockState blockstate2 = upState.updateShape(direction.getOpposite(), world.getBlockState(pos1), world, mutable, pos1);
               updateOrDestroy(upState, blockstate2, world, mutable, var1, var2);
            }
         }
      }
   }

   private RedstoneSide getConnectingSide(BlockGetter world, BlockPos pos, Direction dir) {
      return this.getConnectingSide(world, pos, dir, !world.getBlockState(pos.above()).isRedstoneConductor(world, pos));
   }

   private RedstoneSide getConnectingSide(BlockGetter world, BlockPos pos, Direction dir, boolean canClimbUp) {
      BlockPos facingPos = pos.relative(dir);
      BlockState facingState = world.getBlockState(facingPos);
      if (canClimbUp) {
         boolean canSurvive = this.canSurviveOn(world, facingPos, facingState);
         if (canSurvive && this.canClimbTo(world.getBlockState(facingPos.above()), world, facingPos.above(), null)) {
            if (facingState.isFaceSturdy(world, facingPos, dir.getOpposite())) {
               return RedstoneSide.UP;
            }

            return RedstoneSide.SIDE;
         }
      }

      return this.canConnectTo(facingState, world, facingPos, dir)
            || !facingState.isRedstoneConductor(world, facingPos) && this.canConnectTo(world.getBlockState(facingPos.below()), world, facingPos.below(), null)
         ? RedstoneSide.SIDE
         : RedstoneSide.NONE;
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      BlockPos blockpos = pos.below();
      BlockState blockstate = world.getBlockState(blockpos);
      return this.canSurviveOn(world, blockpos, blockstate);
   }

   private boolean canSurviveOn(BlockGetter world, BlockPos pos, BlockState state) {
      return state.isFaceSturdy(world, pos, Direction.UP) || state.is(Blocks.HOPPER);
   }

   protected boolean canClimbTo(BlockState state, BlockGetter world, BlockPos pos, @Nullable Direction dir) {
      Block b = state.getBlock();
      return state.is(ModTags.LIGHTABLE_BY_GUNPOWDER)
         || b instanceof ILightable
         || TntBehavior.explodesWhenExploded(state)
         || TntBehavior.explodesWhenHitByFlamingArrow(state)
         || b instanceof AbstractCandleBlock;
   }

   protected boolean canConnectTo(BlockState state, BlockGetter world, BlockPos pos, @Nullable Direction dir) {
      return state.is(ModTags.LIGHTS_GUNPOWDER) || this.canClimbTo(state, world, pos, dir);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return switch (rotation) {
         case CLOCKWISE_180 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (RedstoneSide)state.getValue(SOUTH)))
                  .setValue(EAST, (RedstoneSide)state.getValue(WEST)))
               .setValue(SOUTH, (RedstoneSide)state.getValue(NORTH)))
            .setValue(WEST, (RedstoneSide)state.getValue(EAST));
         case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (RedstoneSide)state.getValue(EAST)))
                  .setValue(EAST, (RedstoneSide)state.getValue(SOUTH)))
               .setValue(SOUTH, (RedstoneSide)state.getValue(WEST)))
            .setValue(WEST, (RedstoneSide)state.getValue(NORTH));
         case CLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (RedstoneSide)state.getValue(WEST)))
                  .setValue(EAST, (RedstoneSide)state.getValue(NORTH)))
               .setValue(SOUTH, (RedstoneSide)state.getValue(EAST)))
            .setValue(WEST, (RedstoneSide)state.getValue(SOUTH));
         default -> state;
      };
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return switch (mirror) {
         case LEFT_RIGHT -> (BlockState)((BlockState)state.setValue(NORTH, (RedstoneSide)state.getValue(SOUTH)))
            .setValue(SOUTH, (RedstoneSide)state.getValue(NORTH));
         case FRONT_BACK -> (BlockState)((BlockState)state.setValue(EAST, (RedstoneSide)state.getValue(WEST)))
            .setValue(WEST, (RedstoneSide)state.getValue(EAST));
         default -> super.mirror(state, mirror);
      };
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moving) {
      if (!oldState.is(state.getBlock()) && !world.isClientSide) {
         world.scheduleTick(pos, this, getDelay());

         for (Direction direction : Plane.VERTICAL) {
            world.updateNeighborsAt(pos.relative(direction), this);
         }

         this.updateNeighborsOfNeighboringWires(world, pos);
      }
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!isMoving && !state.is(newState.getBlock())) {
         super.onRemove(state, world, pos, newState, isMoving);
         if (!world.isClientSide) {
            for (Direction direction : Direction.values()) {
               world.updateNeighborsAt(pos.relative(direction), this);
            }

            this.updateNeighborsOfNeighboringWires(world, pos);
         }
      }
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean moving) {
      super.neighborChanged(state, world, pos, neighborBlock, neighborPos, moving);
      if (!world.isClientSide) {
         world.scheduleTick(pos, this, getDelay());
      }
   }

   private void updateNeighborsOfNeighboringWires(Level world, BlockPos pos) {
      for (Direction direction : Plane.HORIZONTAL) {
         this.checkCornerChangeAt(world, pos.relative(direction));
      }

      for (Direction direction1 : Plane.HORIZONTAL) {
         BlockPos blockpos = pos.relative(direction1);
         if (world.getBlockState(blockpos).isRedstoneConductor(world, blockpos)) {
            this.checkCornerChangeAt(world, blockpos.above());
         } else {
            this.checkCornerChangeAt(world, blockpos.below());
         }
      }
   }

   private void checkCornerChangeAt(Level world, BlockPos pos) {
      if (world.getBlockState(pos).is(this)) {
         world.updateNeighborsAt(pos, this);

         for (Direction direction : Direction.values()) {
            world.updateNeighborsAt(pos.relative(direction), this);
         }
      }
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      ItemInteractionResult lightUp = super.useItemOn(stack, state, level, pos, player, hand, hitResult);
      if (lightUp.consumesAction()) {
         return lightUp;
      }

      if (Utils.mayPerformBlockAction(player, pos, player.getItemInHand(hand)) && (isCross(state) || isDot(state))) {
         BlockState blockstate = isCross(state) ? this.defaultBlockState() : this.crossState;
         blockstate = (BlockState)blockstate.setValue(BURNING, (Integer)state.getValue(BURNING));
         blockstate = this.getConnectionState(level, blockstate, pos);
         if (blockstate != state) {
            level.setBlock(pos, blockstate, 3);
            this.updatesOnShapeChange(level, pos, state, blockstate);
            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   private void updatesOnShapeChange(Level world, BlockPos pos, BlockState state, BlockState newState) {
      for (Direction direction : Plane.HORIZONTAL) {
         BlockPos blockpos = pos.relative(direction);
         if (((RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected()
               != ((RedstoneSide)newState.getValue((Property)PROPERTY_BY_DIRECTION.get(direction))).isConnected()
            && world.getBlockState(blockpos).isRedstoneConductor(world, blockpos)) {
            world.updateNeighborsAtExceptFromFacing(blockpos, newState.getBlock(), direction.getOpposite());
         }
      }
   }

   public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      int burning = (Integer)state.getValue(BURNING);
      if (!world.isClientSide) {
         if (burning == 8) {
            world.removeBlock(pos, false);
            GunpowderExplosion.explode(world, pos);
         } else if (burning > 0) {
            if (burning >= getSpreadAge()) {
               this.lightUpNeighbouringWires(pos, state, world);
            }

            world.setBlockAndUpdate(pos, (BlockState)state.setValue(BURNING, burning + 1));
            world.scheduleTick(pos, this, getDelay());
         } else {
            for (Direction dir : Direction.values()) {
               BlockPos p = pos.relative(dir);
               if (canBlockLightMeOnFire(world, p)) {
                  this.tryLightUp(null, state, pos, world, FireSoundType.FLAMING_ARROW);
                  world.scheduleTick(pos, this, getDelay());
                  break;
               }
            }
         }
      }
   }

   public boolean tryLightUp(Entity entity, BlockState state, BlockPos pos, LevelAccessor world, FireSoundType fireSourceType) {
      boolean ret = super.tryLightUp(entity, state, pos, world, fireSourceType);
      if (ret) {
         if (!world.isClientSide()) {
            ((Level)world).blockEvent(pos, this, 0, 0);
         }

         world.scheduleTick(pos, this, getDelay());
      }

      return ret;
   }

   private void lightUpByWire(BlockState state, BlockPos pos, LevelAccessor level) {
      if (!this.isLitUp(state, level, pos)) {
         if (!level.isClientSide()) {
            ((Level)level).blockEvent(pos, this, 0, 0);
         }

         this.setLitUp(state, level, pos, true);
         level.playSound(null, pos, ModSounds.GUNPOWDER_IGNITE.get(), SoundSource.BLOCKS, 2.0F, 1.9F + level.getRandom().nextFloat() * 0.1F);
      }
   }

   protected void lightUpNeighbouringWires(BlockPos pos, BlockState state, Level world) {
      for (Direction dir : Plane.HORIZONTAL) {
         RedstoneSide side = (RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(dir));
         BlockState neighbourState;
         BlockPos p;
         if (side == RedstoneSide.UP) {
            p = pos.relative(dir).above();
            neighbourState = world.getBlockState(p);
         } else {
            if (side != RedstoneSide.SIDE) {
               continue;
            }

            p = pos.relative(dir);
            neighbourState = world.getBlockState(p);
            if (!neighbourState.is(this) && !neighbourState.isRedstoneConductor(world, pos)) {
               p = p.below();
               neighbourState = world.getBlockState(p);
            }
         }

         if (neighbourState.is(this)) {
            world.scheduleTick(p, this, Math.max(getDelay() - 1, 1));
            this.lightUpByWire(neighbourState, p, world);
         }
      }
   }

   protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
      if (!level.isClientSide && this.canSurvive(state, level, pos)) {
         this.tryLightUp(null, state, pos, level, FireSoundType.FLAMING_ARROW);
      } else {
         super.onExplosionHit(state, level, pos, explosion, dropConsumer);
      }
   }

   public void fallOn(Level world, BlockState state, BlockPos pos, Entity entity, float height) {
      super.fallOn(world, state, pos, entity, height);
      if (height > 1.0F) {
         this.tryExtinguish(entity, world.getBlockState(pos), pos, world);
      }
   }

   public void onCaughtFire(BlockState state, Level world, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter) {
   }

   @Override
   public boolean isLitUp(BlockState state, BlockGetter level, BlockPos pos) {
      return (Integer)state.getValue(BURNING) != 0;
   }

   public void setLitUp(BlockState state, LevelAccessor world, BlockPos pos, boolean lit) {
      world.setBlock(pos, (BlockState)state.setValue(BURNING, lit ? 1 : 0), 3);
   }

   public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
      if (eventID == 0) {
         this.animateTick((BlockState)state.setValue(BURNING, 1), world, pos, world.random);
         return true;
      } else {
         return super.triggerEvent(state, world, pos, eventID, eventParam);
      }
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      int i = (Integer)state.getValue(BURNING);
      if (i != 0) {
         for (Direction direction : Plane.HORIZONTAL) {
            RedstoneSide redstoneside = (RedstoneSide)state.getValue((Property)PROPERTY_BY_DIRECTION.get(direction));
            switch (redstoneside) {
               case UP:
                  this.spawnParticlesAlongLine(world, random, pos, i, direction, Direction.UP, -0.5F, 0.5F);
               case SIDE:
                  this.spawnParticlesAlongLine(world, random, pos, i, Direction.DOWN, direction, 0.0F, 0.5F);
                  break;
               case NONE:
               default:
                  this.spawnParticlesAlongLine(world, random, pos, i, Direction.DOWN, direction, 0.0F, 0.3F);
            }
         }
      }
   }

   private void spawnParticlesAlongLine(Level world, RandomSource rand, BlockPos pos, int burning, Direction dir1, Direction dir2, float from, float to) {
      float f = to - from;
      float in = (7.5F - (burning - 1)) / 7.5F;
      if (rand.nextFloat() < 1.0F * f * in) {
         float f2 = from + f * rand.nextFloat();
         double x = pos.getX() + 0.5 + 0.4375F * dir1.getStepX() + f2 * dir2.getStepX();
         double y = pos.getY() + 0.5 + 0.4375F * dir1.getStepY() + f2 * dir2.getStepY();
         double z = pos.getZ() + 0.5 + 0.4375F * dir1.getStepZ() + f2 * dir2.getStepZ();
         float velY = burning / 15.0F * 0.03F;
         float velX = rand.nextFloat() * 0.02F - 0.01F;
         float velZ = rand.nextFloat() * 0.02F - 0.01F;
         world.addParticle(ParticleTypes.FLAME, x, y, z, velX, velY, velZ);
         world.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z, velX, velY, velZ);
      }
   }

   public enum Type implements StringRepresentable {
      DEFAULT,
      TRIGGERED,
      HIDDEN;

      public boolean canRender() {
         return this != HIDDEN;
      }

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public boolean isHidden() {
         return this != DEFAULT;
      }

      public boolean canBeTriggered() {
         return this == HIDDEN;
      }

      public boolean isDefault() {
         return this == DEFAULT;
      }
   }
}
