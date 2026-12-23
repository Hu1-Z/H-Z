package bin.cnpcplus.mixin.villagertrade;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.villagertrade.NameOnlyOffer;

@Mixin(value = MerchantOffer.class, remap = false)
public abstract class MixinMerchantOfferNameOnly implements NameOnlyOffer {
   @Unique
   private boolean cnpcplus$nameOnly;
   @Unique
   private boolean cnpcplus$customOffer;

   @Override
   public void cnpcplus$setNameOnly(boolean value) {
      this.cnpcplus$nameOnly = value;
      this.cnpcplus$customOffer = true;
   }

   @Override
   public boolean cnpcplus$isNameOnly() {
      return this.cnpcplus$nameOnly;
   }

   @Inject(method = "satisfiedBy", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$nameOnlyMatch(ItemStack givenA, ItemStack givenB, CallbackInfoReturnable<Boolean> cir) {
      if (this.cnpcplus$customOffer) {
         MerchantOffer offer = (MerchantOffer)this;
         ItemStack costA = offer.getCostA();
         ItemStack costB = offer.getCostB();
         cir.setReturnValue(
            this.cnpcplus$matchesCost(givenA, costA, offer.getItemCostA())
               && this.cnpcplus$matchesCost(givenB, costB, (ItemCost)offer.getItemCostB().orElse(null))
         );
      }
   }

   @Unique
   private boolean cnpcplus$matchesCost(ItemStack given, ItemStack cost, ItemCost requirement) {
      if (cost.isEmpty()) {
         return given.isEmpty();
      } else if (!given.isEmpty() && given.getCount() >= cost.getCount()) {
         return this.cnpcplus$nameOnly
            ? given.getItem() == cost.getItem() && given.getHoverName().getString().equals(cost.getHoverName().getString())
            : requirement != null && requirement.test(given);
      } else {
         return false;
      }
   }
}
