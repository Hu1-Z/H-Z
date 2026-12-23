package com.ordana.immersive_weathering.neoforge;

import com.google.common.collect.ImmutableBiMap.Builder;
import com.ordana.immersive_weathering.integrations.IntegrationHandler;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.FlowingFluid;

public class IWPlatformStuffImpl {
   public static void addExtraMossyBlocks(Builder<Block, Block> builder) {
      if (IntegrationHandler.quark) {
      }
   }

   public static void addExtraCrackedBlocks(Builder<Block, Block> builder) {
      if (IntegrationHandler.quark) {
      }
   }

   public static FlowingFluid getFlowingFluid(LiquidBlock block) {
      return (FlowingFluid)block.defaultBlockState().getFluidState().getType();
   }

   public static void addFeatureToBiome(Decoration step, TagKey<Biome> tagKey, ResourceKey<PlacedFeature> feature) {
   }
}
