package dev.fieldmed.mixin;

import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FoodData.class})
abstract class PeacefulFoodDataMixin {
   @Shadow
   private float exhaustionLevel;
   @Shadow
   private float saturationLevel;
   @Shadow
   private int foodLevel;

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void fieldmed$drainFoodInPeaceful(Player var1, CallbackInfo var2) {
      if (!var1.getAbilities().invulnerable
         && !var1.isSpectator()
         && var1.level().getDifficulty() == Difficulty.PEACEFUL
         && this.exhaustionLevel > 4.0F
         && this.saturationLevel <= 0.0F
         && this.foodLevel > 0) {
         this.foodLevel--;
      }
   }
}
