package top.cnpcplus.mixin;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.station.StationRecipes;

@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot", remap = false)
public class MixinBrewingPotionSlot {
   @Inject(
      method = "mayPlaceItem(Lnet/minecraft/world/item/alchemy/PotionBrewing;Lnet/minecraft/world/item/ItemStack;)Z",
      at = @At("RETURN"),
      cancellable = true,
      require = 1
   )
   private static void cnpcplus$accept(PotionBrewing brewing, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      for (int i = 0; i < 3; i++) {
         if (StationRecipes.accepts(1, i, stack, false)) {
            cir.setReturnValue(true);
            return;
         }
      }
   }

   @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true, require = 1)
   private void cnpcplus$outputCount(CallbackInfoReturnable<Integer> cir) {
      ItemStack stack = ((Slot)this).getItem();
      if (stack.getCount() > 1) {
         cir.setReturnValue(stack.getMaxStackSize());
      }
   }
}
