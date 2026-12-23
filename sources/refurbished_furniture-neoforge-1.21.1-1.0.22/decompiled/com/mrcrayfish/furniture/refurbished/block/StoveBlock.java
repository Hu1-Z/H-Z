package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.BasicLootBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.StoveBlockEntity;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.data.DropWithName;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class StoveBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier, WorldlyContainerHolder, DropWithName {
   private static final MapCodec<StoveBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(MetalType.CODEC.fieldOf("metal_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, StoveBlock::new)
   );
   private final MetalType type;

   public StoveBlock(MetalType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH))
                  .setValue(OPEN, false))
               .setValue(POWERED, false))
            .setValue(LIT, false)
      );
      this.type = type;
   }

   public MetalType getMetalType() {
      return this.type;
   }

   protected MapCodec<StoveBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape topShape = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape baseShape = Block.box(2.0, 1.0, 0.0, 16.0, 14.0, 16.0);
      VoxelShape bottomShape = Block.box(2.0, 0.0, 0.0, 16.0, 1.0, 16.0);
      VoxelShape closedDoorShape = Block.box(0.0, 1.0, 0.0, 2.0, 14.0, 16.0);
      VoxelShape openDoorShape = Block.box(-11.0, 1.0, 0.0, 2.0, 3.0, 16.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, state -> {
         boolean open = (Boolean)state.getValue(OPEN);
         Direction direction = (Direction)state.getValue(DIRECTION);
         List<VoxelShape> shapes = new ArrayList<>(List.of(topShape));
         shapes.add(VoxelShapeHelper.rotateHorizontally(baseShape, direction));
         shapes.add(VoxelShapeHelper.rotateHorizontally(bottomShape, direction));
         shapes.add(VoxelShapeHelper.rotateHorizontally(open ? openDoorShape : closedDoorShape, direction));
         return VoxelShapeHelper.combine(shapes);
      })));
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (((Direction)state.getValue(DIRECTION)).getOpposite() == result.getDirection()) {
         if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StoveBlockEntity stove) {
            player.openMenu(stove);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof StoveBlockEntity stove) {
         stove.onDestroyed(pos);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbourPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, block, neighbourPos, movedByPiston);
      if (pos.above().equals(neighbourPos) && level.getBlockEntity(pos) instanceof StoveBlockEntity stove) {
         stove.onNeighbourChanged();
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN});
      builder.add(new Property[]{POWERED});
      builder.add(new Property[]{LIT});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return Services.BLOCK_ENTITY.createStoveBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return !level.isClientSide() ? createTicker(type, (BlockEntityType)ModBlockEntities.STOVE.get(), StoveBlockEntity::serverTick) : null;
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof BasicLootBlockEntity blockEntity) {
         blockEntity.updateOpenerCount();
      }
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL);
   }

   public WorldlyContainer getContainer(BlockState state, LevelAccessor accessor, BlockPos pos) {
      return accessor.getBlockEntity(pos) instanceof StoveBlockEntity stove ? stove.getContainer() : null;
   }
}
