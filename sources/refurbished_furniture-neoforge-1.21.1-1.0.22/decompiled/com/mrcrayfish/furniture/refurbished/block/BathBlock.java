package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mrcrayfish.furniture.refurbished.blockentity.BathBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class BathBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   protected static final VoxelShape BASE_SHAPE = Block.box(0.0, 2.0, 0.0, 32.0, 16.0, 16.0);
   protected static final VoxelShape COLLISION_SHAPE = Shapes.join(BASE_SHAPE, Block.box(2.0, 4.0, 2.0, 28.0, 16.0, 14.0), BooleanOp.ONLY_FIRST);
   public static final EnumProperty<BathBlock.Type> TYPE = EnumProperty.create("type", BathBlock.Type.class);

   public BathBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(TYPE, BathBlock.Type.BOTTOM)
      );
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      return ImmutableMap.copyOf(
         states.stream()
            .collect(
               Collectors.toMap(
                  state -> (BlockState)state,
                  state -> state.getValue(TYPE) == BathBlock.Type.HEAD
                     ? VoxelShapeHelper.rotateHorizontally(BASE_SHAPE.move(-1.0, 0.0, 0.0), (Direction)state.getValue(DIRECTION))
                     : VoxelShapeHelper.rotateHorizontally(BASE_SHAPE, (Direction)state.getValue(DIRECTION))
               )
            )
      );
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
      return state.getValue(TYPE) == BathBlock.Type.HEAD
         ? VoxelShapeHelper.rotateHorizontally(COLLISION_SHAPE.move(-1.0, 0.0, 0.0), (Direction)state.getValue(DIRECTION))
         : VoxelShapeHelper.rotateHorizontally(COLLISION_SHAPE, (Direction)state.getValue(DIRECTION));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction direction = context.getHorizontalDirection();
      Level level = context.getLevel();
      BlockPos headPos = context.getClickedPos().relative(direction);
      return level.getBlockState(headPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(headPos)
         ? (BlockState)this.defaultBlockState().setValue(DIRECTION, direction)
         : null;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack) {
      super.setPlacedBy(level, pos, state, entity, stack);
      if (!level.isClientSide()) {
         BlockPos headPos = pos.relative((Direction)state.getValue(DIRECTION));
         level.setBlock(headPos, (BlockState)state.setValue(TYPE, BathBlock.Type.HEAD), 3);
         level.blockUpdated(pos, Blocks.AIR);
         state.updateNeighbourShapes(level, pos, 3);
      }
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      super.onRemove(state, level, pos, newState, isMoving);
      if (!state.is(newState.getBlock())) {
         Direction direction = (Direction)state.getValue(DIRECTION);
         BathBlock.Type type = (BathBlock.Type)state.getValue(TYPE);
         BlockPos otherPos = pos.relative(type == BathBlock.Type.HEAD ? direction.getOpposite() : direction);
         BlockState otherState = level.getBlockState(otherPos);
         if (otherState.getBlock() instanceof BathBlock && otherState.getValue(TYPE) != type) {
            level.removeBlock(otherPos, false);
         }
      }
   }

   public ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result
   ) {
      return level.getBlockEntity(pos) instanceof BathBlockEntity bath ? bath.interact(player, hand, result) : ItemInteractionResult.SUCCESS;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{TYPE});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BathBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide() ? createTicker(type, (BlockEntityType)ModBlockEntities.BATH.get(), BathBlockEntity::clientTick) : null;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource source) {
      if (level.getBlockEntity(pos) instanceof BathBlockEntity bath) {
         FluidContainer container = bath.getFluidContainer();
         if (container == null || container.isEmpty()) {
            return;
         }

         double fullness = (double)container.getStoredAmount() / container.getCapacity();
         if (fullness < 0.6) {
            return;
         }

         container.getStoredFluid().defaultFluidState().animateTick(level, pos, source);
      }
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (level.getBlockEntity(pos) instanceof BathBlockEntity bath) {
         FluidContainer container = bath.getFluidContainer();
         if (container == null || container.isEmpty()) {
            return;
         }

         double fullness = (double)container.getStoredAmount() / container.getCapacity();
         double startY = pos.getY() + 0.25;
         double endY = pos.getY() + 0.9375 * fullness;
         if (entity.getY() < startY || entity.getY() > endY) {
            return;
         }

         if (container.getStoredFluid().isSame(Fluids.LAVA)) {
            entity.lavaHurt();
         } else if (container.getStoredFluid().isSame(Fluids.WATER)) {
            if (!entity.isSilent() && entity.wasOnFire) {
               float volume = 0.7F;
               float pitch = 1.6F + 0.4F * (level.random.nextFloat() - level.random.nextFloat());
               level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, entity.getSoundSource(), volume, pitch);
            }

            entity.clearFire();
         }
      }
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }

   public enum Type implements StringRepresentable {
      HEAD("head"),
      BOTTOM("bottom");

      private final String name;

      Type(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
