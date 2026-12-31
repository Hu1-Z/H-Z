package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Player.class})
abstract class PeacefulRefillMixin {
   @WrapOperation(
      method = {"aiStep"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/food/FoodData;setFoodLevel(I)V"
      )}
   )
   private void fieldmed$skipFreeFood(FoodData var1, int var2, Operation<Void> var3) {
      Player var4 = (Player)(Object)this;
      if (var4.getAbilities().invulnerable || var4.isSpectator()) {
         var3.call(new Object[]{var1, var2});
      }
   }

   @WrapOperation(
      method = {"aiStep"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/food/FoodData;setSaturation(F)V"
      )}
   )
   private void fieldmed$skipFreeSaturation(FoodData var1, float var2, Operation<Void> var3) {
      Player var4 = (Player)(Object)this;
      if (var4.getAbilities().invulnerable || var4.isSpectator()) {
         var3.call(new Object[]{var1, var2});
      }
   }
}
