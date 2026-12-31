package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.fieldmed.Hunger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Player.class})
abstract class ActionExhaustionMixin {
   @WrapOperation(
      method = {"jumpFromGround"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V"
      )}
   )
   private void fieldmed$jump(Player var1, float var2, Operation<Void> var3) {
      if (var1 instanceof ServerPlayer var4) {
         Hunger.jump(var4);
      } else {
         var3.call(new Object[]{var1, var2});
      }
   }
}
