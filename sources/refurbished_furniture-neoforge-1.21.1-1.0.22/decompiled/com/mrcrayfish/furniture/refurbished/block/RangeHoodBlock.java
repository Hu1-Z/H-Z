package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.blockentity.RangeHoodBlockEntity;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RangeHoodBlock extends FurnitureHorizontalEntityBlock implements BlockTagSupplier {
   private static final MapCodec<RangeHoodBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(MetalType.CODEC.fieldOf("metal_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, RangeHoodBlock::new)
   );
   private final MetalType type;

   public RangeHoodBlock(MetalType type, Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH)).setValue(POWERED, false)
      );
      this.type = type;
   }

   public MetalType getMetalType() {
      return this.type;
   }

   protected MapCodec<RangeHoodBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, o -> baseShape)));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWERED});
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new RangeHoodBlockEntity(pos, state);
   }

   public static int light(BlockState state) {
      return state.getValue(POWERED) ? 10 : 0;
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }
}
