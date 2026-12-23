package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.LanternHitEnchantments;
import dev.rilith.swinginglanterns.client.util.CreateCompatClientHelper;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class PlayerStartAttackMixin {
   @Inject(method = "doAttack()Z", at = @At("HEAD"))
   private void swinginglanterns$recordAttackClick(CallbackInfoReturnable<Boolean> cir) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.player != null) {
         CreateCompatClientHelper.onAttackClick(LanternHitEnchantments.knockbackLevel(client.player));
      }
   }
}
