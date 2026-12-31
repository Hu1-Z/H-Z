package dev.fieldmed.mixin;

import dev.fieldmed.Kit;
import dev.fieldmed.Pockets;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Slot.class})
abstract class KitSlotMixin {
   @Inject(
      method = {"mayPlace"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fieldmed$limit(ItemStack var1, CallbackInfoReturnable<Boolean> var2) {
      Slot var3 = (Slot)(Object)this;
      if (var3.container instanceof Inventory var4 && Kit.active(var4.player) && !Pockets.allows(var3.getSlotIndex(), var1)) {
         var2.setReturnValue(false);
      }
   }
}
