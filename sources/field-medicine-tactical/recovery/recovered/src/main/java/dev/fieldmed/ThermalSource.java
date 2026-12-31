package dev.fieldmed;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public enum ThermalSource {
   CANDLE(1, 10),
   TORCH(2, 20),
   FIRE(3, 50),
   CAMPFIRE(5, 50),
   FURNACE(5, 100),
   LAVA(7, 150),
   WATER(0, -10),
   SNOW(1, -10),
   ICE(1, -20),
   PACKED_ICE(3, -50),
   POWDER_SNOW(0, -100),
   BLUE_ICE(5, -150);

   public final int radius;
   public final int hundredthsPerHalfMinute;

   private ThermalSource(int var3, int var4) {
      this.radius = var3;
      this.hundredthsPerHalfMinute = var4;
   }

   static ThermalSource fromBlock(BlockState var0) {
      Block var1 = var0.getBlock();
      if (var1 instanceof CandleBlock || var1 instanceof CandleCakeBlock) {
         return CANDLE;
      } else if (var1 instanceof TorchBlock || var1 instanceof LanternBlock) {
         return TORCH;
      } else if (var1 instanceof BaseFireBlock || var1 == Blocks.MAGMA_BLOCK) {
         return FIRE;
      } else if (var1 instanceof CampfireBlock) {
         return CAMPFIRE;
      } else if (var1 instanceof AbstractFurnaceBlock) {
         return FURNACE;
      } else if (var0.getFluidState().is(FluidTags.LAVA)) {
         return LAVA;
      } else if (var1 == Blocks.SNOW || var1 == Blocks.SNOW_BLOCK) {
         return SNOW;
      } else if (var1 == Blocks.ICE || var1 == Blocks.FROSTED_ICE) {
         return ICE;
      } else if (var1 == Blocks.PACKED_ICE) {
         return PACKED_ICE;
      } else if (var1 == Blocks.POWDER_SNOW) {
         return POWDER_SNOW;
      } else if (var1 == Blocks.BLUE_ICE) {
         return BLUE_ICE;
      } else {
         return var0.getFluidState().is(FluidTags.WATER) ? WATER : null;
      }
   }

   static int candles(BlockState var0) {
      return var0.getOptionalValue(BlockStateProperties.CANDLES).orElse(1);
   }
}
