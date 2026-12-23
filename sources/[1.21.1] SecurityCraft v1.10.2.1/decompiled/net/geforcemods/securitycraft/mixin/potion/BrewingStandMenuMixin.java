package net.geforcemods.securitycraft.mixin.potion;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BrewingStandMenu.class, priority = 1100)
public class BrewingStandMenuMixin {
   @ModifyExpressionValue(
      method = "quickMoveStack",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z")
   )
   private boolean securitycraft$preventPotionShiftClickToTopSlot(boolean original, @Local(ordinal = 0) ItemStack stack) {
      return !(stack.getItem() instanceof PotionItem) && original;
   }
}
