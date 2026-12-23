package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.Map;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.moonlight.api.misc.InvPlacer;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.common.block.IRopeConnection;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.InstantPulleyMover;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.DecoBlocksCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractRopeBlock extends WaterBlock implements IRopeConnection {
   public static final VoxelShape COLLISION_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0);
   public static final BooleanProperty KNOT = ModBlockProperties.KNOT;
   private final Map<BlockState, VoxelShape> shapes;

   public AbstractRopeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(KNOT, false)).setValue(WATERLOGGED, false));
      this.shapes = this.makeShapes();
   }

   private static boolean findConnectedPulley(Level world, BlockPos pos, Player player, int it, Rotation rot) {
      BlockState state = world.getBlockState(pos);
      Block b = state.getBlock();
      if (b instanceof AbstractRopeBlock) {
         return findConnectedPulley(world, pos.above(), player, it + 1, rot);
      } else {
         return b instanceof PulleyBlock pulley && it != 0 ? pulley.windPulley(state, pos, world, rot, null) : false;
      }
   }

   public boolean canBeReplaced(BlockState state, Fluid fluid) {
      return false;
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return this.shapes.getOrDefault(state.setValue(WATERLOGGED, false), Shapes.block());
   }

   protected abstract Map<BlockState, VoxelShape> makeShapes();

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{WATERLOGGED, KNOT});
   }

   public boolean isLadder(BlockState state, LevelReader world, BlockPos pos, LivingEntity entity) {
      return this.hasConnection(Direction.DOWN, state) && (this.hasConnection(Direction.UP, state) || entity.position().y() - pos.getY() < 0.8125);
   }

   @Override
   public abstract boolean hasConnection(Direction var1, BlockState var2);

   @Override
   public abstract BlockState setConnection(Direction var1, BlockState var2, boolean var3);

   public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      if (!CommonConfigs.Functional.ROPE_HORIZONTAL.get()) {
         return Shapes.empty();
      } else {
         return (this.hasConnection(Direction.UP, state) || !context.isAbove(COLLISION_SHAPE, pos, true) && this.hasConnection(Direction.DOWN, state))
               && context instanceof EntityCollisionContext ec
               && ec.getEntity() instanceof LivingEntity
            ? Shapes.empty()
            : this.getShape(state, worldIn, pos, context);
      }
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      boolean isHorizontal = !this.hasConnection(Direction.UP, state) && !this.hasConnection(Direction.DOWN, state);
      return isHorizontal && CommonConfigs.Functional.ROPE_HORIZONTAL.get() ? false : super.isPathfindable(state, pathComputationType);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
      if (!worldIn.isClientSide()) {
         worldIn.scheduleTick(currentPos, this, 1);
      }

      stateIn = this.updateConnection(stateIn, facing, currentPos, worldIn);
      if (facing == Direction.DOWN && !worldIn.isClientSide() && CompatHandler.DECO_BLOCKS) {
         DecoBlocksCompat.tryConvertingRopeChandelier(facingState, worldIn, facingPos);
      }

      return stateIn;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      boolean hasWater = context.getLevel().getFluidState(pos).getType() == Fluids.WATER;
      BlockState state = this.withConnections(this.defaultBlockState(), pos, world);
      return (BlockState)state.setValue(WATERLOGGED, hasWater);
   }

   public void onPlace(BlockState state, Level worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (!worldIn.isClientSide) {
         worldIn.scheduleTick(pos, this, 1);
         if (CompatHandler.DECO_BLOCKS) {
            BlockPos down = pos.below();
            DecoBlocksCompat.tryConvertingRopeChandelier(worldIn.getBlockState(down), worldIn, down);
         }
      }
   }

   public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      MutableBlockPos mutable = pos.mutable().move(Direction.UP);
      BlockState upstate = world.getBlockState(mutable);
      if (upstate.getBlock() instanceof AbstractRopeBlock) {
         return true;
      }

      if (IRopeConnection.isSupportingCeiling(mutable, world)) {
         return true;
      }

      if (CommonConfigs.Functional.ROPE_HORIZONTAL.get()) {
         for (Direction direction : Plane.HORIZONTAL) {
            BlockPos facingPos = mutable.setWithOffset(pos, direction);
            BlockState sideState = world.getBlockState(facingPos);
            Block b = sideState.getBlock();
            if (b instanceof AbstractRopeBlock) {
               return true;
            }

            if (this.shouldConnectToFace(this.defaultBlockState(), sideState, facingPos, direction, world)) {
               return true;
            }
         }
      }

      return false;
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      if (!this.canSurvive(state, level, pos)) {
         level.destroyBlock(pos, true);
      } else {
         for (Direction dir : Direction.values()) {
            if (dir != Direction.UP && level.getBlockState(pos.relative(dir)).is(BlockTags.FIRE)) {
               level.scheduleTick(pos.relative(dir), Blocks.FIRE, 2 + level.random.nextInt(1));

               for (Direction d2 : Plane.HORIZONTAL) {
                  BlockPos fp = pos.relative(d2);
                  if (BaseFireBlock.canBePlacedAt(level, fp, d2.getOpposite())) {
                     BlockState fireState = BaseFireBlock.getState(level, fp);
                     if (fireState.hasProperty(FireBlock.AGE)) {
                        fireState = (BlockState)fireState.setValue(FireBlock.AGE, 14);
                     }

                     level.setBlockAndUpdate(fp, fireState);
                     level.scheduleTick(pos.relative(dir), Blocks.FIRE, 2 + level.random.nextInt(1));
                  }
               }

               return;
            }
         }
      }
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      Item i = stack.getItem();
      if (i == this.asItem()) {
         if (hit.getDirection().getAxis() == Axis.Y || this.hasConnection(Direction.DOWN, state) || this.hasConnection(Direction.UP, state)) {
            if (this.hasConnection(Direction.UP, state) && !this.hasConnection(Direction.DOWN, state)) {
               state = this.setConnection(Direction.DOWN, state, true);
               level.setBlock(pos, state, 0);
            }

            if (InstantPulleyMover.addRopeDown(pos.below(), level, player, hand, this)) {
               SoundType soundtype = state.getSoundType();
               level.playSound(player, pos, soundtype.getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
         }

         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      } else {
         if (stack.isEmpty()) {
            if (RopeBlock.canHoldLeashKnot(state) && !LeadItem.leashableInArea(level, pos, l -> l.getLeashHolder() == player).isEmpty()) {
               if (!level.isClientSide) {
                  LeadItem.bindPlayerMobs(player, level, pos);
               }

               return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (this.hasConnection(Direction.UP, state)
               && findConnectedPulley(level, pos, player, 0, player.isShiftKeyDown() ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90)) {
               return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }

            if (!player.isShiftKeyDown()
               && hand == InteractionHand.MAIN_HAND
               && (
                  level.getBlockState(pos.below()).getBlock() instanceof AbstractRopeBlock
                     || level.getBlockState(pos.above()).getBlock() instanceof AbstractRopeBlock
               )
               && InstantPulleyMover.removeRopeDown(pos.below(), level, this)) {
               level.playSound(player, pos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1.0F, 0.6F);
               if (!player.getAbilities().instabuild) {
                  Utils.addItemOrDrop(player, new ItemStack(this), InvPlacer.handOrExistingOrAnyAvoidEmptyHand(hand));
               }

               return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
         } else if (i instanceof ShearsItem && this.hasConnection(Direction.DOWN, state)) {
            if (!level.isClientSide) {
               level.playSound(null, pos, SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.PLAYERS, 0.8F, 1.3F);
               BlockState newState = (BlockState)this.setConnection(Direction.DOWN, state, false).setValue(KNOT, true);
               level.setBlock(pos, newState, 3);
            }

            return ItemInteractionResult.sidedSuccess(level.isClientSide);
         }

         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn) {
      super.entityInside(state, worldIn, pos, entityIn);
      if (entityIn instanceof Arrow && !worldIn.isClientSide) {
         worldIn.destroyBlock(pos, true, entityIn);
         worldIn.playSound(null, pos, SoundEvents.LEASH_KNOT_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   public boolean skipRendering(BlockState pState, BlockState pAdjacentBlockState, Direction pSide) {
      return pAdjacentBlockState.is(this) || super.skipRendering(pState, pAdjacentBlockState, pSide);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      boolean east = this.hasConnection(Direction.EAST, state);
      boolean south = this.hasConnection(Direction.SOUTH, state);
      boolean west = this.hasConnection(Direction.WEST, state);
      boolean north = this.hasConnection(Direction.NORTH, state);

      return switch (rotation) {
         case CLOCKWISE_180 -> {
            state = this.setConnection(Direction.NORTH, state, south);
            state = this.setConnection(Direction.EAST, state, west);
            state = this.setConnection(Direction.SOUTH, state, north);
            state = this.setConnection(Direction.WEST, state, east);
            yield state;
         }
         case COUNTERCLOCKWISE_90 -> {
            state = this.setConnection(Direction.NORTH, state, east);
            state = this.setConnection(Direction.EAST, state, south);
            state = this.setConnection(Direction.SOUTH, state, west);
            state = this.setConnection(Direction.WEST, state, north);
            yield state;
         }
         case CLOCKWISE_90 -> {
            state = this.setConnection(Direction.NORTH, state, west);
            state = this.setConnection(Direction.EAST, state, north);
            state = this.setConnection(Direction.SOUTH, state, east);
            state = this.setConnection(Direction.WEST, state, south);
            yield state;
         }
         default -> state;
      };
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return switch (mirror) {
         case LEFT_RIGHT -> {
            state = this.setConnection(Direction.NORTH, state, this.hasConnection(Direction.SOUTH, state));
            state = this.setConnection(Direction.SOUTH, state, this.hasConnection(Direction.NORTH, state));
            yield state;
         }
         case FRONT_BACK -> {
            state = this.setConnection(Direction.EAST, state, this.hasConnection(Direction.WEST, state));
            state = this.setConnection(Direction.WEST, state, this.hasConnection(Direction.EAST, state));
            yield state;
         }
         default -> super.mirror(state, mirror);
      };
   }

   @Override
   public boolean canSideAcceptConnection(BlockState state, Direction direction) {
      return true;
   }
}
