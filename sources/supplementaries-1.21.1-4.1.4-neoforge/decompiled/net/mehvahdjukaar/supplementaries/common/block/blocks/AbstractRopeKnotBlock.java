package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.block.IRotatable;
import net.mehvahdjukaar.moonlight.api.block.MimicBlock;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.RopeKnotBlockTile;
import net.mehvahdjukaar.supplementaries.common.utils.BlockUtil;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractRopeKnotBlock extends MimicBlock implements SimpleWaterloggedBlock, EntityBlock, IRotatable {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;
   public static final EnumProperty<ModBlockProperties.PostType> POST_TYPE = ModBlockProperties.POST_TYPE;
   public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
   public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
   public static final BooleanProperty WEST = BlockStateProperties.WEST;
   public static final BooleanProperty EAST = BlockStateProperties.EAST;
   private final Map<BlockState, VoxelShape> shapeMap;

   protected AbstractRopeKnotBlock(Properties properties) {
      super(properties);
      Pair<Map<BlockState, VoxelShape>, Map<BlockState, VoxelShape>> s = this.makeShapes();
      this.shapeMap = (Map<BlockState, VoxelShape>)s.getFirst();
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition
                                       .any())
                                    .setValue(AXIS, Axis.Y))
                                 .setValue(WATERLOGGED, false))
                              .setValue(POST_TYPE, ModBlockProperties.PostType.POST))
                           .setValue(NORTH, false))
                        .setValue(SOUTH, false))
                     .setValue(WEST, false))
                  .setValue(EAST, false))
               .setValue(UP, false))
            .setValue(DOWN, false)
      );
   }

   @Nullable
   public static BlockState convertToRopeKnot(ModBlockProperties.PostType type, BlockState state, Level world, BlockPos pos) {
      if (state.getBlock() instanceof EntityBlock) {
         return null;
      }

      Axis axis = Axis.Y;
      if (state.hasProperty(BlockStateProperties.AXIS)) {
         axis = (Axis)state.getValue(BlockStateProperties.AXIS);
      }

      BlockState newState = (BlockState)((BlockState)ModRegistry.ROPE_KNOT.get().defaultBlockState().setValue(AXIS, axis)).setValue(POST_TYPE, type);
      newState = Block.updateFromNeighbourShapes(newState, world, pos);
      if (!world.setBlock(pos, newState, 0)) {
         return null;
      }

      if (world.getBlockEntity(pos) instanceof RopeKnotBlockTile tile) {
         tile.setHeldBlock(state);
         tile.setChanged();
      }

      newState.updateNeighbourShapes(world, pos, 6);
      return newState;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{WATERLOGGED, POST_TYPE, AXIS, NORTH, SOUTH, WEST, EAST, UP, DOWN});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new RopeKnotBlockTile(pPos, pState);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return BlockUtil.getBlockEntitySafely(world, pos) instanceof RopeKnotBlockTile tile ? tile.getShape() : super.getShape(state, world, pos, context);
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter reader, BlockPos pos) {
      return this.shapeMap.getOrDefault(state.setValue(WATERLOGGED, false), Shapes.block());
   }

   public VoxelShape getBlockSupportShape(BlockState state, BlockGetter reader, BlockPos pos) {
      return this.shapeMap.getOrDefault(state.setValue(WATERLOGGED, false), Shapes.block());
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return BlockUtil.getBlockEntitySafely(world, pos) instanceof RopeKnotBlockTile tile
         ? tile.getCollisionShape()
         : super.getCollisionShape(state, world, pos, context);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   @Nullable
   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      boolean tallerThanABlock = BlockUtil.getBlockEntitySafely(level, pos) instanceof RopeKnotBlockTile tile && tile.getCollisionShape().max(Axis.Y) > 1.0;
      return tallerThanABlock ? PathType.FENCE : null;
   }

   protected Pair<Map<BlockState, VoxelShape>, Map<BlockState, VoxelShape>> makeShapes() {
      Map<BlockState, VoxelShape> shapesBuilder = new HashMap<>();
      Map<BlockState, VoxelShape> collisionBuilder = new HashMap<>();
      VoxelShape down = Block.box(6.0, 0.0, 6.0, 10.0, 13.0, 10.0);
      VoxelShape up = Block.box(6.0, 9.0, 6.0, 10.0, 16.0, 10.0);
      VoxelShape north = this.getSideShape();
      VoxelShape south = MthUtils.rotateVoxelShape(north, Direction.SOUTH);
      VoxelShape west = MthUtils.rotateVoxelShape(north, Direction.WEST);
      VoxelShape east = MthUtils.rotateVoxelShape(north, Direction.EAST);
      UnmodifiableIterator var9 = this.stateDefinition.getPossibleStates().iterator();

      while (var9.hasNext()) {
         BlockState state = (BlockState)var9.next();
         if (!(Boolean)state.getValue(WATERLOGGED)) {
            int w = ((ModBlockProperties.PostType)state.getValue(POST_TYPE)).getWidth();
            double o = (16 - w) / 2.0;
            VoxelShape v;
            VoxelShape c;
            switch ((Axis)state.getValue(AXIS)) {
               case X:
                  v = Block.box(0.0, o, o, 16.0, o + w, o + w);
                  c = v;
                  break;
               case Z:
                  v = Block.box(o, o, 0.0, o + w, o + w, 16.0);
                  c = v;
                  break;
               default:
                  v = Block.box(o, 0.0, o, o + w, 16.0, o + w);
                  c = Block.box(o, 0.0, o, o + w, 24.0, o + w);
            }

            if ((Boolean)state.getValue(DOWN)) {
               v = Shapes.or(v, down);
            }

            if ((Boolean)state.getValue(UP)) {
               v = Shapes.or(v, up);
            }

            if ((Boolean)state.getValue(NORTH)) {
               v = Shapes.or(v, north);
            }

            if ((Boolean)state.getValue(SOUTH)) {
               v = Shapes.or(v, south);
            }

            if ((Boolean)state.getValue(WEST)) {
               v = Shapes.or(v, west);
            }

            if ((Boolean)state.getValue(EAST)) {
               v = Shapes.or(v, east);
            }

            c = Shapes.or(c, v);
            c = c.optimize();
            v = v.optimize();
            boolean flag = true;

            for (VoxelShape existing : shapesBuilder.values()) {
               if (existing.equals(v)) {
                  shapesBuilder.put(state, existing);
                  flag = false;
                  break;
               }
            }

            if (flag) {
               shapesBuilder.put(state, v);
            }

            boolean flag2 = true;

            for (VoxelShape existing : collisionBuilder.values()) {
               if (existing.equals(c)) {
                  collisionBuilder.put(state, existing);
                  flag2 = false;
                  break;
               }
            }

            if (flag2) {
               collisionBuilder.put(state, c);
            }
         }
      }

      return Pair.of(ImmutableMap.copyOf(shapesBuilder), ImmutableMap.copyOf(collisionBuilder));
   }

   public abstract VoxelShape getSideShape();

   public BlockState rotate(BlockState state, Rotation rotation) {
      state = switch (rotation) {
         case CLOCKWISE_180 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(SOUTH)))
                  .setValue(EAST, (Boolean)state.getValue(WEST)))
               .setValue(SOUTH, (Boolean)state.getValue(NORTH)))
            .setValue(WEST, (Boolean)state.getValue(EAST));
         case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(EAST)))
                  .setValue(EAST, (Boolean)state.getValue(SOUTH)))
               .setValue(SOUTH, (Boolean)state.getValue(WEST)))
            .setValue(WEST, (Boolean)state.getValue(NORTH));
         case CLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(WEST)))
                  .setValue(EAST, (Boolean)state.getValue(NORTH)))
               .setValue(SOUTH, (Boolean)state.getValue(EAST)))
            .setValue(WEST, (Boolean)state.getValue(SOUTH));
         default -> state;
      };
      if (rotation == Rotation.CLOCKWISE_180) {
         return state;
      }

      return switch ((Axis)state.getValue(AXIS)) {
         case X -> (BlockState)state.setValue(AXIS, Axis.Z);
         case Z -> (BlockState)state.setValue(AXIS, Axis.X);
         default -> state;
      };
   }

   public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation direction) {
      BlockState s = this.rotate(state, direction);
      this.onRotated(s, state, level, pos, direction, Direction.UP, null);
      return s;
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return switch (mirror) {
         case LEFT_RIGHT -> (BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(SOUTH))).setValue(SOUTH, (Boolean)state.getValue(NORTH));
         case FRONT_BACK -> (BlockState)((BlockState)state.setValue(EAST, (Boolean)state.getValue(WEST))).setValue(WEST, (Boolean)state.getValue(EAST));
         default -> super.mirror(state, mirror);
      };
   }

   public Optional<BlockState> getRotatedState(BlockState state, LevelAccessor world, BlockPos pos, Rotation rotation, Direction axis, @Nullable Vec3 hit) {
      return axis.getAxis() == Axis.Y ? Optional.of(this.rotate(state, rotation)) : Optional.empty();
   }

   public void onRotated(BlockState newState, BlockState oldState, LevelAccessor world, BlockPos pos, Rotation rotation, Direction axis, @Nullable Vec3 hit) {
      if (axis.getAxis() == Axis.Y && world.getBlockEntity(pos) instanceof RopeKnotBlockTile tile) {
         BlockState mimic = tile.getHeldBlock();
         BlockState newMimic = tile.getHeldBlock().rotate(rotation);
         if (newMimic != mimic) {
            tile.setHeldBlock(newMimic);
            tile.setChanged();
         }
      }
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      boolean flag = fluidstate.is(FluidTags.WATER) && fluidstate.getAmount() == 8;
      return (BlockState)this.defaultBlockState().setValue(WATERLOGGED, flag);
   }
}
