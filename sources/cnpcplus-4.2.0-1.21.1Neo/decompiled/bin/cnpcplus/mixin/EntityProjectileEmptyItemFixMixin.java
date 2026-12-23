package bin.cnpcplus.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import noppes.npcs.entity.EntityProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityProjectile.class, remap = false)
public class EntityProjectileEmptyItemFixMixin {
   @Inject(method = "setThrownItem", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$preventEmptyStack(ItemStack item, CallbackInfo ci) {
      if (item == null || item.isEmpty()) {
         ci.cancel();
      }
   }

   @Redirect(
      method = "onHit",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityProjectile;getItemDisplay()Lnet/minecraft/world/item/ItemStack;"),
      require = 1
   )
   private ItemStack cnpcplus$fallbackEmptyStack(EntityProjectile self) {
      ItemStack stack = self.getItemDisplay();
      return stack != null && !stack.isEmpty() ? stack : new ItemStack(Items.SNOWBALL);
   }
}
