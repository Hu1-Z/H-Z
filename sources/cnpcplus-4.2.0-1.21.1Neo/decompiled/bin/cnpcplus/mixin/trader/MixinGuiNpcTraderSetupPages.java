package bin.cnpcplus.mixin.trader;

import bin.cnpcplus.trader.TraderPager;
import bin.cnpcplus.trader.network.PacketTraderPage;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.roles.GuiNpcTraderSetup;
import noppes.npcs.roles.RoleTrader;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNpcTraderSetup.class, remap = false)
public class MixinGuiNpcTraderSetupPages {
   @Shadow(remap = false)
   private RoleTrader role;

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$pageControls(CallbackInfo ci) {
      GuiNpcTraderSetup self = (GuiNpcTraderSetup)this;
      int page = TraderPager.getPage(this.role);
      int count = TraderPager.getPageCount(this.role);
      int l = self.guiLeft;
      int t = self.guiTop;
      self.addLabel(new GuiLabel(8, I18n.get("cnpcplus.trader.pageTitle", new Object[0]), l + 260, t + 112));
      self.addTextField(new GuiTextFieldNop(11, self, l + 260, t + 122, 150, 20, TraderPager.getPageTitle(this.role)));
      self.addLabel(new GuiLabel(9, page + 1 + "/" + count, l + 340, t + 150));
      self.addButton(new GuiButtonNop(self, 110, l + 214, t + 184, 88, 20, I18n.get("cnpcplus.trader.prevPage", new Object[0])));
      self.addButton(new GuiButtonNop(self, 111, l + 306, t + 184, 88, 20, I18n.get("cnpcplus.trader.nextPage", new Object[0])));
      self.addButton(new GuiButtonNop(self, 112, l + 214, t + 204, 180, 20, I18n.get("cnpcplus.trader.deletePage", new Object[]{page + 1, count})));
   }

   @Inject(method = "save", at = @At("HEAD"))
   private void cnpcplus$saveTitle(CallbackInfo ci) {
      this.cnpcplus$applyTitle();
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$onPage(GuiButtonNop button, CallbackInfo ci) {
      if (button.id >= 110 && button.id <= 112) {
         this.cnpcplus$applyTitle();
         int page = TraderPager.getPage(this.role);
         int count = TraderPager.getPageCount(this.role);
         if (button.id == 110) {
            int target = page - 1;
            if (target < 0) {
               ci.cancel();
               return;
            }

            TraderPager.switchPage(this.role, target);
            PacketDistributor.sendToServer(new PacketTraderPage(target, false), new CustomPacketPayload[0]);
         } else if (button.id == 111) {
            int target = page + 1;
            if (target >= count) {
               TraderPager.addPage(this.role);
            }

            TraderPager.switchPage(this.role, target);
            PacketDistributor.sendToServer(new PacketTraderPage(target, false), new CustomPacketPayload[0]);
         } else {
            if (!TraderPager.removePage(this.role, page)) {
               ci.cancel();
               return;
            }

            PacketDistributor.sendToServer(new PacketTraderPage(page, true), new CustomPacketPayload[0]);
         }

         ((GuiNpcTraderSetup)this).init();
         ci.cancel();
      }
   }

   @Inject(method = "unFocused", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$onUnfocused(GuiTextFieldNop textField, CallbackInfo ci) {
      if (textField.id == 11) {
         this.cnpcplus$applyTitle();
         ci.cancel();
      }
   }

   private void cnpcplus$applyTitle() {
      GuiNpcTraderSetup self = (GuiNpcTraderSetup)this;
      GuiTextFieldNop tf = self.getTextField(11);
      if (tf != null) {
         int page = TraderPager.getPage(this.role);
         TraderPager.setPageTitle(this.role, page, tf.getValue());
      }
   }
}
