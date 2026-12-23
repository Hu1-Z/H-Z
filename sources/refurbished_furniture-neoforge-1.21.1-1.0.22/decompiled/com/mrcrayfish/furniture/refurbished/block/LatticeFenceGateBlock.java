package com.mrcrayfish.furniture.refurbished.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;

public class LatticeFenceGateBlock extends FenceGateBlock implements BlockTagSupplier {
   private static final MapCodec<FenceGateBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> ((LatticeFenceGateBlock)block).type), propertiesCodec())
         .apply(builder, LatticeFenceGateBlock::new)
   );
   private final WoodType type;

   public LatticeFenceGateBlock(WoodType type, Properties properties) {
      super(type, properties);
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   public MapCodec<FenceGateBlock> codec() {
      return CODEC;
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_AXE);
   }
}
