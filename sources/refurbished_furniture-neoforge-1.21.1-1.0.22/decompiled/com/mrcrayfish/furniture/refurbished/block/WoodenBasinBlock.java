package com.mrcrayfish.furniture.refurbished.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;

public class WoodenBasinBlock extends BasinBlock {
   private static final MapCodec<WoodenBasinBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(WoodType.CODEC.fieldOf("wood_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, WoodenBasinBlock::new)
   );
   private final WoodType type;

   public WoodenBasinBlock(WoodType type, Properties properties) {
      super(properties);
      this.type = type;
   }

   public WoodType getWoodType() {
      return this.type;
   }

   protected MapCodec<WoodenBasinBlock> codec() {
      return CODEC;
   }
}
