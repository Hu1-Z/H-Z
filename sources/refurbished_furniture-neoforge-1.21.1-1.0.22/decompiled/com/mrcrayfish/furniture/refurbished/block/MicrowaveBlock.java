package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.BasicLootBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.MicrowaveBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.DropWithName;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.util.VoxelShapeHelper;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class MicrowaveBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier, DropWithName {
   private static final MapCodec<MicrowaveBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(MetalType.CODEC.fieldOf("metal_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, MicrowaveBlock::new)
   );
   private final MetalType type;

   public MicrowaveBlock(MetalType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(OPEN, false)
      );
      this.type = type;
   }

   public MetalType getMetalType() {
      return this.type;
   }

   protected MapCodec<MicrowaveBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(3.0, 0.0, 1.0, 13.0, 9.0, 15.0);
      return ImmutableMap.copyOf(
         states.stream()
            .collect(
               Collectors.toMap(state -> (BlockState)state, state -> VoxelShapeHelper.rotateHorizontally(baseShape, (Direction)state.getValue(DIRECTION)))
            )
      );
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (((Direction)state.getValue(DIRECTION)).getOpposite() == result.getDirection()) {
         if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MicrowaveBlockEntity microwave) {
            player.openMenu(microwave);
            return InteractionResult.CONSUME;
         } else {
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new MicrowaveBlockEntity(pos, state);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof BasicLootBlockEntity entity) {
         entity.updateOpenerCount();
      }
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL);
   }
}
