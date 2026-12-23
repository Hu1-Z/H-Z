package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class GrouperBlock extends HorizontalDirectionalBlock {
   public static final EnumProperty<ModBlockProperties.GrouperMatch> MATCH = ModBlockProperties.GROUPER_MATCH;
   public static final BooleanProperty OPEN_SIDES = ModBlockProperties.OPEN_SIDES;
   private static final MapCodec<GrouperBlock> CODEC = simpleCodec(GrouperBlock::new);
   private static final int MAX_ENTITIES_PER_SIDE = 16;
   private static final int ENTITY_SCAN_RATE = 8;

   public GrouperBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
               .setValue(MATCH, ModBlockProperties.GrouperMatch.NONE))
            .setValue(OPEN_SIDES, false)
      );
   }

   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, MATCH, OPEN_SIDES});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction facing = context.getHorizontalDirection().getOpposite();
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing)).setValue(OPEN_SIDES, hasOpenSides(level, pos, facing));
      ModBlockProperties.GrouperMatch match = canCompareEntities(state) ? ModBlockProperties.GrouperMatch.NONE : findBlockMatch(level, pos, facing);
      return (BlockState)state.setValue(MATCH, match);
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (!oldState.is(this) && canCompareEntities(state)) {
         this.updateNextTick(level, pos);
      }

      if (state.getValue(MATCH) != ModBlockProperties.GrouperMatch.NONE) {
         this.updateNeighborsBehind(level, pos, state);
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
      if (neighborBlock == this) {
         this.updateNextTick(level, pos);
      } else {
         this.updateMatchState(state, level, pos);
      }
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if (direction.getAxis() != ((Direction)state.getValue(FACING)).getClockWise().getAxis()) {
         return state;
      }

      this.updateNextTick(level, pos);
      BlockPos otherPos = pos.relative(direction.getOpposite());
      boolean openSides = isOpenSide(neighborState, level, neighborPos, direction.getOpposite())
         && isOpenSide(level.getBlockState(otherPos), level, otherPos, direction);
      return (BlockState)state.setValue(OPEN_SIDES, openSides);
   }

   private void updateNextTick(LevelAccessor level, BlockPos pos) {
      if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
         level.scheduleTick(pos, this, 1);
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      Direction facing = (Direction)state.getValue(FACING);
      if (!canCompareEntities(state)) {
         this.updateMatchState(state, level, pos);
      } else {
         List<Entity> left = getEntitiesInside(level, pos.relative(facing.getCounterClockWise()));
         List<Entity> right = left.isEmpty() ? List.of() : getEntitiesInside(level, pos.relative(facing.getClockWise()));
         this.setMatch(state, level, pos, findEntityMatch(left, right));
         level.scheduleTick(pos, this, 8);
      }
   }

   private void updateMatchState(BlockState state, Level level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      if (canCompareEntities(state)) {
         this.updateNextTick(level, pos);
      } else {
         this.setMatch(state, level, pos, findBlockMatch(level, pos, facing));
      }
   }

   private void setMatch(BlockState state, Level level, BlockPos pos, ModBlockProperties.GrouperMatch match) {
      if (match != state.getValue(MATCH)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(MATCH, match));
         this.updateNeighborsBehind(level, pos, state);
      }
   }

   private void updateNeighborsBehind(Level level, BlockPos pos, BlockState state) {
      level.updateNeighborsAt(pos.relative(((Direction)state.getValue(FACING)).getOpposite()), this);
   }

   private static boolean isOpenSide(BlockState state, BlockGetter level, BlockPos pos, Direction towardsGrouper) {
      return !state.isFaceSturdy(level, pos, towardsGrouper);
   }

   private static boolean hasOpenSides(BlockGetter level, BlockPos pos, Direction facing) {
      BlockPos left = pos.relative(facing.getCounterClockWise());
      BlockPos right = pos.relative(facing.getClockWise());
      return isOpenSide(level.getBlockState(left), level, left, facing.getClockWise())
         && isOpenSide(level.getBlockState(right), level, right, facing.getCounterClockWise());
   }

   private static boolean canCompareEntities(BlockState state) {
      return (Boolean)state.getValue(OPEN_SIDES) && CommonConfigs.Redstone.GROUPER_ENTITIES.get();
   }

   private static List<Entity> getEntitiesInside(Level level, BlockPos pos) {
      List<Entity> entities = new ArrayList<>();
      level.getEntities(EntityTypeTest.forClass(Entity.class), new AABB(pos), EntitySelector.NO_SPECTATORS, entities, 16);
      return entities;
   }

   private static ModBlockProperties.GrouperMatch findEntityMatch(List<Entity> left, List<Entity> right) {
      ModBlockProperties.GrouperMatch match = ModBlockProperties.GrouperMatch.NONE;

      for (Entity l : left) {
         for (Entity r : right) {
            if (l.getType() == r.getType()) {
               if (isExactEntityMatch(l, r)) {
                  return ModBlockProperties.GrouperMatch.FULL;
               }

               match = ModBlockProperties.GrouperMatch.PARTIAL;
            }
         }
      }

      return match;
   }

   private static boolean isExactEntityMatch(Entity a, Entity b) {
      if (a instanceof ItemEntity ia && b instanceof ItemEntity ib) {
         return ItemStack.isSameItemSameComponents(ia.getItem(), ib.getItem());
      } else if (a instanceof ItemFrame fa && b instanceof ItemFrame fb) {
         return ItemStack.isSameItemSameComponents(fa.getItem(), fb.getItem());
      } else if (a instanceof FallingBlockEntity fa && b instanceof FallingBlockEntity fb) {
         return fa.getBlockState() == fb.getBlockState();
      } else if (a instanceof LivingEntity la && b instanceof LivingEntity lb && la.isBaby() != lb.isBaby()) {
         return false;
      } else if (!a.hasCustomName() && !b.hasCustomName()) {
         if (a instanceof Sheep sa && b instanceof Sheep sb) {
            return sa.getColor() == sb.getColor();
         } else if (a instanceof VillagerDataHolder va && b instanceof VillagerDataHolder vb) {
            return va.getVillagerData().getProfession() == vb.getVillagerData().getProfession();
         } else {
            return a instanceof VariantHolder<?> va && b instanceof VariantHolder<?> vb ? Objects.equals(va.getVariant(), vb.getVariant()) : false;
         }
      } else {
         return Objects.equals(a.getCustomName(), b.getCustomName());
      }
   }

   private static ModBlockProperties.GrouperMatch findBlockMatch(BlockGetter level, BlockPos pos, Direction facing) {
      BlockState left = level.getBlockState(pos.relative(facing.getCounterClockWise()));
      BlockState right = level.getBlockState(pos.relative(facing.getClockWise()));
      if (!left.isAir() && left.is(right.getBlock())) {
         return left == right ? ModBlockProperties.GrouperMatch.FULL : ModBlockProperties.GrouperMatch.PARTIAL;
      } else {
         return ModBlockProperties.GrouperMatch.NONE;
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!isMoving && !state.is(newState.getBlock()) && state.getValue(MATCH) != ModBlockProperties.GrouperMatch.NONE) {
         this.updateNeighborsBehind(level, pos, state);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return side == state.getValue(FACING) ? ((ModBlockProperties.GrouperMatch)state.getValue(MATCH)).power : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return this.getSignal(state, level, pos, side);
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
      return direction == state.getValue(FACING);
   }
}
