package dev.fieldmed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

final class Exposure {
   private static final int RANGE = 7;
   int heat;
   int limitedHeat;
   int cold;

   void accept(ThermalSource var1, int var2, double var3, boolean var5) {
      int var6 = var1.radius * var2;
      if (var6 == 0 ? var5 : !(var3 > (double)(var6 * var6))) {
         int var7 = 2 * var1.hundredthsPerHalfMinute * var2;
         if (var7 < 0) {
            this.cold = Math.min(this.cold, var7);
         } else if (!(var3 <= 1.0) && var1 != ThermalSource.LAVA && var1 != ThermalSource.FIRE) {
            this.limitedHeat = Math.max(this.limitedHeat, var7);
         } else {
            this.heat = Math.max(this.heat, var7);
         }
      }
   }

   int apply(int var1, int var2, int var3) {
      int var4 = var1 + var2 + this.cold + this.heat;
      if (this.limitedHeat > this.heat && var4 < 216000) {
         var4 = Math.min(216000, var4 + this.limitedHeat - this.heat);
      }

      if (var3 > 0 && var4 < 216000) {
         var4 = Math.min(216000, var4 + var3);
      }

      if (var3 < 0 && var4 > 216000) {
         var4 = Math.max(216000, var4 + var3);
      }

      return Math.clamp((long)var4, 180000, 252000);
   }

   static Exposure sample(ServerPlayer var0, ThermalRules var1) {
      Exposure var2 = new Exposure();
      ServerLevel var3 = var0.serverLevel();
      BlockPos var4 = var0.blockPosition();
      AABB var5 = var0.getBoundingBox().deflate(0.001);
      MutableBlockPos var6 = new MutableBlockPos();

      for (int var7 = -7; var7 <= 7; var7++) {
         for (int var8 = -7; var8 <= 7; var8++) {
            int var9 = var7 * var7 + var8 * var8;
            if (var9 <= 49) {
               var6.setWithOffset(var4, var7, 0, var8);
               if (var3.hasChunkAt(var6)) {
                  int var10 = (int)Math.sqrt((double)(49 - var9));

                  for (int var11 = -var10; var11 <= var10; var11++) {
                     var6.setWithOffset(var4, var7, var11, var8);
                     BlockState var12 = var3.getBlockState(var6);
                     if (!var12.isAir()) {
                        ThermalSource var13 = var1.blocks.get(var12.getBlock());
                        boolean var14 = var13 != null;
                        if (!var14) {
                           var13 = ThermalSource.fromBlock(var12);
                        }

                        if (var13 != null && var12.getOptionalValue(BlockStateProperties.LIT).orElse(true)) {
                           int var15 = var13 == ThermalSource.CANDLE ? ThermalSource.candles(var12) : 1;
                           boolean var16 = false;
                           if (var13.radius == 0) {
                              if (!var14 && var13 != ThermalSource.POWDER_SNOW) {
                                 var16 = var0.isInWater() && var5.intersects(new AABB(var6));
                              } else {
                                 var16 = var5.intersects(new AABB(var6));
                              }
                           }

                           var2.accept(var13, var15, (double)(var9 + var11 * var11), var16);
                        }
                     }
                  }
               }
            }
         }
      }

      if (!var1.entities.isEmpty()) {
         for (Entity var17 : var3.getEntities(var0, var5.inflate(7.0), var1x -> var1.entities.containsKey(var1x.getType()))) {
            var2.accept(var1.entities.get(var17.getType()), 1, var17.distanceToSqr(var0), var5.intersects(var17.getBoundingBox()));
         }
      }

      return var2;
   }
}
