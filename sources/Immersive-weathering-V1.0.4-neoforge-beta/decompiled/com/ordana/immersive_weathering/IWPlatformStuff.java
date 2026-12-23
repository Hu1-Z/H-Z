package com.ordana.immersive_weathering;

import com.google.common.collect.ImmutableBiMap.Builder;
import com.ordana.immersive_weathering.neoforge.IWPlatformStuffImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.FlowingFluid;
import org.jetbrains.annotations.Contract;

public class IWPlatformStuff {
   @Contract
   @ExpectPlatform
   @Transformed
   public static FlowingFluid getFlowingFluid(LiquidBlock liquidBlock) {
      return IWPlatformStuffImpl.getFlowingFluid(liquidBlock);
   }

   @ExpectPlatform
   @Transformed
   public static void addFeatureToBiome(Decoration step, TagKey<Biome> tagKey, ResourceKey<PlacedFeature> feature) {
      IWPlatformStuffImpl.addFeatureToBiome(step, tagKey, feature);
   }

   @ExpectPlatform
   @Transformed
   public static void addExtraMossyBlocks(Builder<Block, Block> builder) {
      IWPlatformStuffImpl.addExtraMossyBlocks(builder);
   }

   @ExpectPlatform
   @Transformed
   public static void addExtraCrackedBlocks(Builder<Block, Block> builder) {
      IWPlatformStuffImpl.addExtraCrackedBlocks(builder);
   }
}
