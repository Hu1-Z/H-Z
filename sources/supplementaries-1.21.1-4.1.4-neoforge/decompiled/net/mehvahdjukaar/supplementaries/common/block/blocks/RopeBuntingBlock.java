package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.block.IRotatable;
import net.mehvahdjukaar.moonlight.api.block.IWashable;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BuntingBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class RopeBuntingBlock extends AbstractRopeBlock implements EntityBlock, IRotatable, IWashable {
   public static final EnumProperty<ModBlockProperties.Bunting> NORTH = ModBlockProperties.NORTH_BUNTING;
   public static final EnumProperty<ModBlockProperties.Bunting> SOUTH = ModBlockProperties.SOUTH_BUNTING;
   public static final EnumProperty<ModBlockProperties.Bunting> WEST = ModBlockProperties.WEST_BUNTING;
   public static final EnumProperty<ModBlockProperties.Bunting> EAST = ModBlockProperties.EAST_BUNTING;
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
   public static final BooleanProperty FLIP_TILE = ModBlockProperties.FLIP_TILE;
   public static final Map<Direction, EnumProperty<ModBlockProperties.Bunting>> HORIZONTAL_FACING_TO_PROPERTY_MAP = (Map<Direction, EnumProperty<ModBlockProperties.Bunting>>)Util.make(
      Maps.newEnumMap(Direction.class), directions -> {
         directions.put(Direction.NORTH, NORTH);
         directions.put(Direction.EAST, EAST);
         directions.put(Direction.SOUTH, SOUTH);
         directions.put(Direction.WEST, WEST);
      }
   );
   public final Map<BlockState, BlockState> buntingToRope = new Object2ObjectOpenHashMap();

   public RopeBuntingBlock(Properties properties) {
      super(properties);
      UnmodifiableIterator var2 = this.stateDefinition.getPossibleStates().iterator();

      while (var2.hasNext()) {
         BlockState state = (BlockState)var2.next();
         BlockState state1 = state;

         for (Direction dir : Plane.HORIZONTAL) {
            state1 = this.setConnection(dir, state1, this.hasConnection(dir, state1));
         }

         this.buntingToRope.put(state, state1);
      }

      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(FLIP_TILE, false));
   }

   private static Optional<Direction> findClosestConnection(BlockState state, BlockPos pos, Vec3 hit) {
      Vector3f hitPos = hit.subtract(pos.getX() + 0.5, 0.0, pos.getZ() + 0.5).toVector3f();
      List<Direction> availableDir = Plane.HORIZONTAL.stream().filter(dir -> ((AbstractRopeBlock)state.getBlock()).hasConnection(dir, state)).toList();
      return availableDir.stream().min((a, b) -> {
         Vector3f v1 = a.step();
         Vector3f v2 = b.step();
         float d1 = v1.distanceSquared(hitPos);
         float d2 = v2.distanceSquared(hitPos);
         return Float.compare(d1, d2);
      });
   }

   public static boolean canSupportBunting(BlockState state, int index) {
      Direction dir = Direction.from2DDataValue(index);
      return ((ModBlockProperties.Bunting)state.getValue((Property)HORIZONTAL_FACING_TO_PROPERTY_MAP.get(dir))).isConnected();
   }

   @Nullable
   public static BlockState fromRope(BlockState state, BlockHitResult hit) {
      BlockState s = fromRope(state);
      Optional<Direction> closest = findClosestConnection(state, hit.getBlockPos(), hit.getLocation());
      return closest.<BlockState>map(
            direction -> (BlockState)s.setValue((Property)HORIZONTAL_FACING_TO_PROPERTY_MAP.get(direction), ModBlockProperties.Bunting.BUNTING)
         )
         .orElse(null);
   }

   public static BlockState fromRope(BlockState state) {
      RopeBuntingBlock block = ModRegistry.BUNTING_ROPE_BLOCK.get();
      BlockState s = block.withPropertiesOf(state);

      for (Direction dir : Plane.HORIZONTAL) {
         s = block.setConnection(dir, s, ((RopeBlock)state.getBlock()).hasConnection(dir, state));
      }

      return s;
   }

   public static BlockState toRope(BlockState state) {
      RopeBlock block = ModRegistry.ROPE.get();
      BlockState s = block.withPropertiesOf(state);

      for (Direction dir : Plane.HORIZONTAL) {
         s = block.setConnection(dir, s, ((RopeBuntingBlock)state.getBlock()).hasConnection(dir, state));
      }

      return s;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NORTH, SOUTH, WEST, EAST, UP, DOWN, FLIP_TILE});
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return super.getShape((BlockState)state.setValue(FLIP_TILE, false), worldIn, pos, context);
   }

   @Override
   protected Map<BlockState, VoxelShape> makeShapes() {
      Map<BlockState, VoxelShape> shapes = new HashMap<>();
      VoxelShape down = Block.box(6.0, 0.0, 6.0, 10.0, 13.0, 10.0);
      VoxelShape up = Block.box(6.0, 9.0, 6.0, 10.0, 16.0, 10.0);
      VoxelShape north = Block.box(6.0, 9.0, 0.0, 10.0, 13.0, 10.0);
      VoxelShape south = Block.box(6.0, 9.0, 6.0, 10.0, 13.0, 16.0);
      VoxelShape west = Block.box(0.0, 9.0, 6.0, 10.0, 13.0, 10.0);
      VoxelShape east = Block.box(6.0, 9.0, 6.0, 16.0, 13.0, 10.0);
      VoxelShape knot = Block.box(6.0, 9.0, 6.0, 10.0, 13.0, 10.0);
      VoxelShape northBunting = Block.box(7.0, 0.0, 0.0, 9.0, 10.0, 8.0);
      VoxelShape southBunting = Block.box(7.0, 0.0, 8.0, 9.0, 10.0, 16.0);
      VoxelShape westBunting = Block.box(0.0, 0.0, 7.0, 8.0, 10.0, 9.0);
      VoxelShape eastBunting = Block.box(8.0, 0.0, 7.0, 16.0, 10.0, 9.0);
      UnmodifiableIterator var13 = this.stateDefinition.getPossibleStates().iterator();

      while (var13.hasNext()) {
         BlockState state = (BlockState)var13.next();
         if (!(Boolean)state.getValue(WATERLOGGED) && !(Boolean)state.getValue(FLIP_TILE)) {
            VoxelShape v = Shapes.empty();
            if ((Boolean)state.getValue(KNOT)) {
               v = Shapes.or(knot, new VoxelShape[0]);
            }

            if ((Boolean)state.getValue(DOWN)) {
               v = Shapes.or(v, down);
            }

            if ((Boolean)state.getValue(UP)) {
               v = Shapes.or(v, up);
            }

            ModBlockProperties.Bunting n = (ModBlockProperties.Bunting)state.getValue(NORTH);
            if (n.isConnected()) {
               v = Shapes.or(v, north);
            }

            if (n.hasBunting()) {
               v = Shapes.or(v, northBunting);
            }

            ModBlockProperties.Bunting s = (ModBlockProperties.Bunting)state.getValue(SOUTH);
            if (s.isConnected()) {
               v = Shapes.or(v, south);
            }

            if (s.hasBunting()) {
               v = Shapes.or(v, southBunting);
            }

            ModBlockProperties.Bunting w = (ModBlockProperties.Bunting)state.getValue(WEST);
            if (w.isConnected()) {
               v = Shapes.or(v, west);
            }

            if (w.hasBunting()) {
               v = Shapes.or(v, westBunting);
            }

            ModBlockProperties.Bunting e = (ModBlockProperties.Bunting)state.getValue(EAST);
            if (e.isConnected()) {
               v = Shapes.or(v, east);
            }

            if (e.hasBunting()) {
               v = Shapes.or(v, eastBunting);
            }

            v = v.optimize();
            boolean flag = true;

            for (VoxelShape existing : shapes.values()) {
               if (existing.equals(v)) {
                  shapes.put(state, existing);
                  flag = false;
                  break;
               }
            }

            if (flag) {
               shapes.put(state, v);
            }
         }
      }

      return new Object2ObjectOpenHashMap(shapes);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   @Override
   public boolean hasConnection(Direction dir, BlockState state) {
      if (dir == Direction.DOWN) {
         return (Boolean)state.getValue(DOWN);
      } else {
         return dir == Direction.UP
            ? (Boolean)state.getValue(UP)
            : ((ModBlockProperties.Bunting)state.getValue((Property)HORIZONTAL_FACING_TO_PROPERTY_MAP.get(dir))).isConnected();
      }
   }

   @Override
   public BlockState setConnection(Direction dir, BlockState state, boolean value) {
      if (dir == Direction.DOWN) {
         return (BlockState)state.setValue(DOWN, value);
      } else {
         return dir == Direction.UP
            ? (BlockState)state.setValue(UP, value)
            : (BlockState)state.setValue(
               (Property)HORIZONTAL_FACING_TO_PROPERTY_MAP.get(dir), value ? ModBlockProperties.Bunting.ROPE : ModBlockProperties.Bunting.NONE
            );
      }
   }

   public Optional<BlockState> getRotatedState(BlockState state, LevelAccessor world, BlockPos pos, Rotation rotation, Direction axis, @Nullable Vec3 hit) {
      return Optional.of(state);
   }

   public Optional<Direction> rotateOverAxis(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation, Direction axis, @Nullable Vec3 hit) {
      return axis.getAxis() == Axis.Y && level.getBlockEntity(pos) instanceof BuntingBlockTile tile && tile.rotateBuntings(state, rotation)
         ? Optional.of(axis)
         : Optional.empty();
   }

   @Override
   public BlockState rotate(BlockState state, Rotation rotation) {
      BlockState s = super.rotate(state, rotation);
      if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
         s = (BlockState)s.setValue(FLIP_TILE, !(Boolean)s.getValue(FLIP_TILE));
      }

      return s;
   }

   public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation direction) {
      BlockState s = this.rotate(state, direction);
      s = (BlockState)s.setValue(FLIP_TILE, false);
      this.rotateOverAxis(state, level, pos, direction, Direction.UP, null);
      return s;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return super.getCollisionShape(this.buntingToRope.get(state), worldIn, pos, context);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BuntingBlockTile(pos, state);
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      if (level.getBlockEntity(pos) instanceof BuntingBlockTile tile) {
         Optional<Direction> closest = findClosestConnection(state, pos, hit.getLocation());
         if (closest.isPresent()) {
            return tile.interactWithPlayerItem(player, hand, stack, closest.get().get2DDataValue());
         }
      }

      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader world, BlockPos pos, Player player) {
      Optional<Direction> closest = findClosestConnection(state, pos, target.getLocation());
      if (world.getBlockEntity(pos) instanceof BuntingBlockTile tile && closest.isPresent()) {
         ItemStack held = tile.getItem(closest.get().get2DDataValue());
         if (!held.isEmpty()) {
            return held.copy();
         }
      }

      return this.getCloneItemStack(world, pos, state);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return ModRegistry.ROPE_ITEM.get().getDefaultInstance();
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
      BlockState newState = super.updateShape(stateIn, facing, facingState, level, pos, facingPos);
      if (facing.getAxis().isHorizontal() && this.hasConnection(facing, stateIn) && level.getBlockEntity(pos) instanceof BuntingBlockTile tile) {
         int index = facing.get2DDataValue();
         ItemStack item = tile.getItem(index);
         if (!item.isEmpty()) {
            if (!canSupportBunting(newState, index)) {
               if (level instanceof Level l) {
                  this.popItem(l, pos, item, facing);
               }

               tile.setItem(index, ItemStack.EMPTY);
               newState = (BlockState)newState.setValue((Property)HORIZONTAL_FACING_TO_PROPERTY_MAP.get(facing), ModBlockProperties.Bunting.NONE);
            } else {
               newState = (BlockState)newState.setValue((Property)HORIZONTAL_FACING_TO_PROPERTY_MAP.get(facing), ModBlockProperties.Bunting.BUNTING);
            }
         }

         if (tile.isEmpty()) {
            newState = toRope(newState);
         }
      }

      return newState;
   }

   public void popItem(Level level, BlockPos pos, ItemStack stack, Direction dir) {
      if (!level.isClientSide && !stack.isEmpty() && level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
         double h = EntityType.ITEM.getHeight() / 2.0 + 0.25;
         Vector3f step = dir.step().mul(0.25F);
         double x = step.x + pos.getX() + 0.5;
         double y = step.y + pos.getY() + 0.5 - h;
         double z = step.z + pos.getZ() + 0.5;
         ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack.copy());
         itemEntity.setDefaultPickUpDelay();
         level.addFreshEntity(itemEntity);
      }
   }

   public boolean tryWash(Level level, BlockPos pos, BlockState state, Vec3 hitVec) {
      Optional<Direction> closest = findClosestConnection(state, pos, hitVec);
      if (level.getBlockEntity(pos) instanceof BuntingBlockTile tile && closest.isPresent()) {
         ItemStack held = tile.getItem(closest.get().get2DDataValue());
         DyeColor color = BlocksColorAPI.getColor(held.getItem());
         if (!held.isEmpty() && color != DyeColor.WHITE) {
            ItemStack newItem = held.transmuteCopy(BlocksColorAPI.changeColor(held.getItem(), DyeColor.WHITE));
            tile.setItem(closest.get().get2DDataValue(), newItem);
            tile.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
            return true;
         }
      }

      return false;
   }
}
