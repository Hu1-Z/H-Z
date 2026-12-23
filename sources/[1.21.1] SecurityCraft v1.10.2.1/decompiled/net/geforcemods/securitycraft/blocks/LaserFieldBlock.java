package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.ILinkedAction;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.blockentities.LaserBlockBlockEntity;
import net.geforcemods.securitycraft.misc.CustomDamageSources;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LaserFieldBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final IntegerProperty BOUNDTYPE = IntegerProperty.create("boundtype", 1, 3);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_X = Block.box(0.0, 6.75, 6.75, 16.0, 9.25, 9.25);
   private static final VoxelShape SHAPE_Y = Block.box(6.75, 0.0, 6.75, 9.25, 16.0, 9.25);
   private static final VoxelShape SHAPE_Z = Block.box(6.75, 6.75, 0.0, 9.25, 9.25, 16.0);

   public LaserFieldBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(BOUNDTYPE, 1)).setValue(WATERLOGGED, false));
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return Shapes.empty();
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (!level.isClientSide && entity instanceof LivingEntity livingEntity) {
         if (!this.getShape(state, level, pos, CollisionContext.of(entity)).bounds().move(pos).intersects(entity.getBoundingBox())) {
            return;
         }

         for (int i = 0; i < ConfigHandler.SERVER.laserBlockRange.get(); i++) {
            BlockPos offsetPos = pos.relative(getFieldDirection(state), i);
            BlockState offsetState = level.getBlockState(offsetPos);
            Block offsetBlock = offsetState.getBlock();
            if (offsetBlock == SCContent.LASER_BLOCK.get() && level.getBlockEntity(offsetPos) instanceof LaserBlockBlockEntity laser) {
               if (laser.isAllowed(entity) || laser.isConsideredInvisible(livingEntity)) {
                  return;
               }

               if (entity instanceof Player player && laser.isOwnedBy(player) && laser.ignoresOwner()) {
                  break;
               }

               if (entity instanceof OwnableEntity ownableEntity && laser.allowsOwnableEntity(ownableEntity)) {
                  return;
               }

               if (laser.isModuleEnabled(ModuleType.REDSTONE)) {
                  if (laser.timeSinceLastToggle() < 500L) {
                     laser.setLastToggleTime(System.currentTimeMillis());
                  } else {
                     int signalLength = laser.getSignalLength();
                     boolean wasPowered = (Boolean)offsetState.getValue(LaserBlock.POWERED);
                     laser.setLastToggleTime(System.currentTimeMillis());
                     level.setBlockAndUpdate(offsetPos, (BlockState)offsetState.cycle(LaserBlock.POWERED));
                     BlockUtils.updateIndirectNeighbors(level, offsetPos, (Block)SCContent.LASER_BLOCK.get());
                     laser.propagate(new ILinkedAction.StateChanged<>(LaserBlock.POWERED, wasPowered, !wasPowered), laser);
                     if (signalLength > 0) {
                        level.scheduleTick(offsetPos, (Block)SCContent.LASER_BLOCK.get(), signalLength);
                     }
                  }
               }

               if (laser.isModuleEnabled(ModuleType.HARMING)) {
                  double damage = (Double)ConfigHandler.SERVER.laserDamage.get();
                  livingEntity.hurt(CustomDamageSources.laser(level.registryAccess()), (float)damage);
               }
               break;
            }
         }
      }
   }

   public static Direction getFieldDirection(BlockState state) {
      return switch (state.getValue(BOUNDTYPE)) {
         case 1 -> Direction.UP;
         case 2 -> Direction.SOUTH;
         case 3 -> Direction.EAST;
         default -> null;
      };
   }

   public static int getBoundType(Direction direction) {
      return switch (direction) {
         case UP, DOWN -> 1;
         case NORTH, SOUTH -> 2;
         case EAST, WEST -> 3;
         default -> throw new MatchException(null, null);
      };
   }

   public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
      if (!level.isClientSide()) {
         int boundType = (Integer)state.getValue(BOUNDTYPE);
         Direction direction = Direction.from3DDataValue((boundType - 1) * 2);
         BlockUtils.removeInSequence(
            (directionToCheck, stateToCheck) -> stateToCheck.getBlock() == this && (Integer)stateToCheck.getValue(BOUNDTYPE) == boundType,
            level,
            pos,
            direction,
            direction.getOpposite()
         );
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch (state.getValue(BOUNDTYPE)) {
         case 1 -> SHAPE_Y;
         case 2 -> SHAPE_Z;
         case 3 -> SHAPE_X;
         default -> Shapes.empty();
      };
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return this.getPotentiallyWaterloggedState(1, ctx.getLevel(), ctx.getClickedPos());
   }

   public BlockState getPotentiallyWaterloggedState(int boundType, Level level, BlockPos pos) {
      return (BlockState)((BlockState)this.defaultBlockState().setValue(BOUNDTYPE, boundType))
         .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{BOUNDTYPE, WATERLOGGED});
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return ItemStack.EMPTY;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new OwnableBlockEntity((BlockEntityType<?>)SCContent.ABSTRACT_BLOCK_ENTITY.get(), pos, state);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      BlockState var10000;
      if (rot == Rotation.CLOCKWISE_180) {
         var10000 = state;
      } else {
         var10000 = (BlockState)state.setValue(BOUNDTYPE, switch (state.getValue(BOUNDTYPE)) {
            case 2 -> 3;
            case 3 -> 2;
            default -> 1;
         });
      }

      return var10000;
   }
}
