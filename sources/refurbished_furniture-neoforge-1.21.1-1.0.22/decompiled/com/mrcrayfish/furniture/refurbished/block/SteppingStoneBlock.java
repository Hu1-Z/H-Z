package com.mrcrayfish.furniture.refurbished.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SteppingStoneBlock extends FurnitureHorizontalBlock implements BlockTagSupplier {
   private static final MapCodec<SteppingStoneBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(StoneType.CODEC.fieldOf("stone_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, SteppingStoneBlock::new)
   );
   private final StoneType type;

   public SteppingStoneBlock(StoneType type, Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(DIRECTION, Direction.NORTH));
      this.type = type;
   }

   public StoneType getStoneType() {
      return this.type;
   }

   protected MapCodec<SteppingStoneBlock> codec() {
      return CODEC;
   }

   @Override
   protected Map<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
      VoxelShape baseShape = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
      return ImmutableMap.copyOf(states.stream().collect(Collectors.toMap(state -> (BlockState)state, o -> baseShape)));
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_PICKAXE);
   }
}
