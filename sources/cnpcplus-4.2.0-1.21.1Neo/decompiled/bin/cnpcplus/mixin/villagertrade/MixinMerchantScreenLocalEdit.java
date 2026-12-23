package bin.cnpcplus.mixin.villagertrade;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.client.gui.GuiVillagerTraderEdit;

@Mixin(value = MerchantScreen.class, remap = false)
public class MixinMerchantScreenLocalEdit {
   @Inject(method = "postButtonClick", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$localEntryClick(CallbackInfo ci) {
      if (this instanceof GuiVillagerTraderEdit screen) {
         int index = ((MerchantScreenAccessor)this).getShopItem();
         ((MerchantMenu)screen.getMenu()).setSelectionHint(index);
         ((MerchantMenu)screen.getMenu()).tryMoveItems(index);
         ci.cancel();
      }
   }
}
