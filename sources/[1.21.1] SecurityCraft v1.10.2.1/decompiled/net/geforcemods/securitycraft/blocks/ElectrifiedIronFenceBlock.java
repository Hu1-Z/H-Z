package net.geforcemods.securitycraft.blocks;

import java.util.Map;
import net.geforcemods.securitycraft.blockentities.ElectrifiedFenceAndGateBlockEntity;
import net.geforcemods.securitycraft.misc.CustomDamageSources;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.data.models.blockstates.PropertyDispatch.QuadFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ElectrifiedIronFenceBlock extends OwnableBlock {
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   protected static final Map<Direction, BooleanProperty> FACING_TO_PROPERTY_MAP = PipeBlock.PROPERTY_BY_DIRECTION
      .entrySet()
      .stream()
      .filter(entry -> ((Direction)entry.getKey()).getAxis().isHorizontal())
      .collect(Util.toMap());
   protected final VoxelShape[] collisionShapes;
   protected final VoxelShape[] shapes;
   private final VoxelShape[] renderShapes;

   public ElectrifiedIronFenceBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(NORTH, false)).setValue(EAST, false))
               .setValue(SOUTH, false))
            .setValue(WEST, false)
      );
      this.renderShapes = this.makeShapes(2.0F, 1.0F, 16.0F, 6.0F, 15.0F);
      this.collisionShapes = this.makeShapes(2.0F, 2.0F, 24.0F, 0.0F, 24.0F);
      this.shapes = this.makeShapes(2.0F, 2.0F, 16.0F, 0.0F, 16.0F);
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.renderShapes[this.getIndex(state)];
   }

   protected VoxelShape[] makeShapes(float nodeWith, float extensionWidth, float nodeHeight, float extensionBottom, float extensionHeight) {
      float f = 8.0F - nodeWith;
      float f1 = 8.0F + nodeWith;
      float f2 = 8.0F - extensionWidth;
      float f3 = 8.0F + extensionWidth;
      VoxelShape voxelshape = Block.box(f, 0.0, f, f1, nodeHeight, f1);
      VoxelShape voxelshape1 = Block.box(f2, extensionBottom, 0.0, f3, extensionHeight, f3);
      VoxelShape voxelshape2 = Block.box(f2, extensionBottom, f2, f3, extensionHeight, 16.0);
      VoxelShape voxelshape3 = Block.box(0.0, extensionBottom, f2, f3, extensionHeight, f3);
      VoxelShape voxelshape4 = Block.box(f2, extensionBottom, f2, 16.0, extensionHeight, f3);
      VoxelShape voxelshape5 = Shapes.or(voxelshape1, voxelshape4);
      VoxelShape voxelshape6 = Shapes.or(voxelshape2, voxelshape3);
      VoxelShape[] returnValue = new VoxelShape[]{
         Shapes.empty(),
         voxelshape2,
         voxelshape3,
         voxelshape6,
         voxelshape1,
         Shapes.or(voxelshape2, voxelshape1),
         Shapes.or(voxelshape3, voxelshape1),
         Shapes.or(voxelshape6, voxelshape1),
         voxelshape4,
         Shapes.or(voxelshape2, voxelshape4),
         Shapes.or(voxelshape3, voxelshape4),
         Shapes.or(voxelshape6, voxelshape4),
         voxelshape5,
         Shapes.or(voxelshape2, voxelshape5),
         Shapes.or(voxelshape3, voxelshape5),
         Shapes.or(voxelshape6, voxelshape5)
      };

      for (int i = 0; i < 16; i++) {
         returnValue[i] = Shapes.or(voxelshape, returnValue[i]);
      }

      return returnValue;
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return this.shapes[this.getIndex(state)];
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return this.collisionShapes[this.getIndex(state)];
   }

   public boolean connectsTo(BlockState state, boolean isFaceSturdy, Direction direction) {
      Block block = state.getBlock();
      boolean isFence = state.is(BlockTags.FENCES) && !state.is(BlockTags.WOODEN_FENCES);
      boolean isFenceGate = block instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(state, direction);
      return !isExceptionForConnection(state) && isFaceSturdy || isFence || isFenceGate;
   }

   private static int getMask(Direction facing) {
      return 1 << facing.get2DDataValue();
   }

   protected int getIndex(BlockState state) {
      int i = 0;
      if ((Boolean)state.getValue(NORTH)) {
         i |= getMask(Direction.NORTH);
      }

      if ((Boolean)state.getValue(EAST)) {
         i |= getMask(Direction.EAST);
      }

      if ((Boolean)state.getValue(SOUTH)) {
         i |= getMask(Direction.SOUTH);
      }

      if ((Boolean)state.getValue(WEST)) {
         i |= getMask(Direction.WEST);
      }

      return i;
   }

   public boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return switch (rot) {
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
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return switch (mirror) {
         case LEFT_RIGHT -> (BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(SOUTH))).setValue(SOUTH, (Boolean)state.getValue(NORTH));
         case FRONT_BACK -> (BlockState)((BlockState)state.setValue(EAST, (Boolean)state.getValue(WEST))).setValue(WEST, (Boolean)state.getValue(EAST));
         default -> super.mirror(state, mirror);
      };
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockGetter level = ctx.getLevel();
      BlockPos clickedPos = ctx.getClickedPos();
      BlockPos northPos = clickedPos.north();
      BlockPos eastPos = clickedPos.east();
      BlockPos southPos = clickedPos.south();
      BlockPos westPos = clickedPos.west();
      BlockState northState = level.getBlockState(northPos);
      BlockState eastState = level.getBlockState(eastPos);
      BlockState southState = level.getBlockState(southPos);
      BlockState westState = level.getBlockState(westPos);
      return (BlockState)((BlockState)((BlockState)((BlockState)super.getStateForPlacement(ctx)
                  .setValue(NORTH, this.connectsTo(northState, northState.isFaceSturdy(level, northPos, Direction.SOUTH), Direction.SOUTH)))
               .setValue(EAST, this.connectsTo(eastState, eastState.isFaceSturdy(level, eastPos, Direction.WEST), Direction.WEST)))
            .setValue(SOUTH, this.connectsTo(southState, southState.isFaceSturdy(level, southPos, Direction.NORTH), Direction.NORTH)))
         .setValue(WEST, this.connectsTo(westState, westState.isFaceSturdy(level, westPos, Direction.EAST), Direction.EAST));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{NORTH, EAST, WEST, SOUTH});
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      return facing.getAxis().getPlane() == Plane.HORIZONTAL
         ? (BlockState)state.setValue(
            (Property)FACING_TO_PROPERTY_MAP.get(facing),
            this.connectsTo(facingState, facingState.isFaceSturdy(level, facingPos, facing.getOpposite()), facing.getOpposite())
         )
         : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return InteractionResult.FAIL;
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      hurtOrConvertEntity(this::getShape, state, level, pos, entity);
   }

   public static void hurtOrConvertEntity(
      QuadFunction<BlockState, BlockGetter, BlockPos, CollisionContext, VoxelShape> shapeGetter, BlockState state, Level level, BlockPos pos, Entity entity
   ) {
      if (level.getGameTime() % 20L == 0L) {
         if (!entity.isRemoved()
            && ((VoxelShape)shapeGetter.apply(state, level, pos, CollisionContext.of(entity)))
               .bounds()
               .move(pos)
               .inflate(0.01)
               .intersects(entity.getBoundingBox())) {
            if (!(entity instanceof ItemEntity)) {
               ElectrifiedFenceAndGateBlockEntity be = (ElectrifiedFenceAndGateBlockEntity)level.getBlockEntity(pos);
               if (entity instanceof Player player) {
                  if (be.isOwnedBy(player) || be.isAllowed(player)) {
                     return;
                  }
               } else if (entity instanceof OwnableEntity ownableEntity) {
                  if (be.allowsOwnableEntity(ownableEntity)) {
                     return;
                  }
               } else if (!level.isClientSide) {
                  LightningBolt lightning = LevelUtils.createLightning(level, Vec3.atBottomCenterOf(pos), true);
                  entity.thunderHit((ServerLevel)level, lightning);
                  entity.clearFire();
                  return;
               }

               entity.hurt(CustomDamageSources.electricity(level.registryAccess()), 6.0F);
            }
         }
      }
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ElectrifiedFenceAndGateBlockEntity(pos, state);
   }
}
