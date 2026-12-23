package bin.cnpcplus.mixin.trader;

import bin.cnpcplus.mixin.AbstractContainerScreenAccess;
import bin.cnpcplus.trader.TraderPager;
import noppes.npcs.containers.ContainerNPCTrader;
import noppes.npcs.shared.client.gui.components.GuiBasicContainer;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiBasicContainer.class, remap = false)
public class MixinGuiBasicContainerTraderPages {
   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$pageButtons(CallbackInfo ci) {
      AbstractContainerScreenAccess access = (AbstractContainerScreenAccess)this;
      if (access.cnpcplus$getMenu() instanceof ContainerNPCTrader trader) {
         GuiBasicContainer var9 = (GuiBasicContainer)this;
         int page = TraderPager.getPage(trader.role);
         int count = TraderPager.getPageCount(trader.role);
         int l = access.cnpcplus$getLeftPos();
         int t = access.cnpcplus$getTopPos();
         if (count > 1) {
            var9.addButton(new GuiButtonNop(var9, 100, l + 10, t + 140, 20, 20, "<"));
            var9.addButton(new GuiButtonNop(var9, 101, l + 195, t + 140, 20, 20, ">"));
         }

         var9.addLabel(new GuiLabel(200, page + 1 + "/" + count, l + 196, t - 12));
      }
   }
}
