package dev.fieldmed;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;

public final class Hunger {
   private Hunger() {
   }

   public static void move(ServerPlayer var0, int var1, boolean var2) {
      double var3 = var2 ? (Double)HealthConfig.SWIM_COST.get() : (Double)HealthConfig.SPRINT_COST.get();
      charge(var0, var3 * (double)var1 / 100.0);
   }

   public static void jump(ServerPlayer var0) {
      charge(var0, var0.isSprinting() ? (Double)HealthConfig.SPRINT_JUMP_COST.get() : (Double)HealthConfig.JUMP_COST.get());
   }

   static void charge(ServerPlayer var0, double var1) {
      if (!(var1 <= 0.0) && Double.isFinite(var1) && !var0.getAbilities().invulnerable && !var0.isSpectator() && var0.isAlive()) {
         if (!(Boolean)HealthConfig.DIRECT_FOOD.get()) {
            var0.causeFoodExhaustion((float)var1);
         } else {
            FoodData var3 = var0.getFoodData();
            if (var3.getFoodLevel() != 0) {
               HealthState var4 = FieldMedicine.state(var0);
               double var5 = var4.foodRemainder + var1 / (Double)HealthConfig.FOOD_COST.get();
               int var7 = (int)Math.floor(var5 + 1.0E-9);
               var4.foodRemainder = Math.max(0.0, var5 - (double)var7);
               if (var7 != 0) {
                  int var8 = Math.max(0, var3.getFoodLevel() - var7);
                  var3.setFoodLevel(var8);
                  if (var3.getSaturationLevel() > (float)var8) {
                     var3.setSaturation((float)var8);
                  }

                  if (var8 == 0) {
                     var4.foodRemainder = 0.0;
                  }
               }
            }
         }
      }
   }
}
