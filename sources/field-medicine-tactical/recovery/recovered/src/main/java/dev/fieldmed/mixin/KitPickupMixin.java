package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.fieldmed.Kit;
import dev.fieldmed.Pockets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemEntity.class})
abstract class KitPickupMixin {
   @Inject(
      method = {"playerTouch"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fieldmed$manual(Player var1, CallbackInfo var2) {
      if (!Kit.canTouch(var1, (ItemEntity)(Object)this)) {
         var2.cancel();
      }
   }

   @WrapOperation(
      method = {"playerTouch"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"
      )}
   )
   private boolean fieldmed$collect(Inventory var1, ItemStack var2, Operation<Boolean> var3) {
      if (var1.player instanceof ServerPlayer var4 && Kit.active(var4)) {
         int var5 = var2.getCount();
         Pockets.collect(var4, var2);
         if (var2.getCount() == var5) {
            return false;
         }

         if (!var2.isEmpty()) {
            ((ItemEntity)(Object)this).setItem(var2.copy());
         }

         return true;
      }

      return (Boolean)var3.call(new Object[]{var1, var2});
   }
}
