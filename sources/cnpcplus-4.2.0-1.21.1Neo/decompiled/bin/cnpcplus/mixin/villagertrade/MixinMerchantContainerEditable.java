package bin.cnpcplus.mixin.villagertrade;

import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.villagertrade.EditableMerchant;

@Mixin(value = MerchantContainer.class, remap = false)
public class MixinMerchantContainerEditable {
   @Shadow
   @Final
   private Merchant merchant;

   @Inject(method = "updateSellItem", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$editableSkipUpdateSellItem(CallbackInfo ci) {
      if (this.merchant instanceof EditableMerchant) {
         ci.cancel();
      }
   }
}
