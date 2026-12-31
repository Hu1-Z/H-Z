package dev.fieldmed.mixin;

import dev.fieldmed.Kit;
import dev.fieldmed.Pockets;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   targets = {"com.raiiiden.fracturepoint.gear.GearMenus"},
   remap = false
)
abstract class CarrierMixin {
   @Inject(
      method = {"open"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void fieldmed$carrier(Player var0, ItemStack var1, CallbackInfo var2) {
      if (Kit.active(var0) && Pockets.group(var1) == 2) {
         var2.cancel();
      }
   }
}
