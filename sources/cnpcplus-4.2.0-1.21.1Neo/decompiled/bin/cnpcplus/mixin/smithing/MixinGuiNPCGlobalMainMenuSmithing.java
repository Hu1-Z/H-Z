package bin.cnpcplus.mixin.smithing;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.mainmenu.GuiNPCGlobalMainMenu;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.smithing.network.PacketOpenSmithingGui;

@Mixin(value = GuiNPCGlobalMainMenu.class, remap = false)
public class MixinGuiNPCGlobalMainMenuSmithing {
   private static final int BTN_SMITHING = 102;

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void cnpcplus$addSmithingButton(CallbackInfo ci) {
      GuiNPCGlobalMainMenu self = (GuiNPCGlobalMainMenu)this;
      int x = self.guiLeft + 285;
      int y = self.guiTop + 10 + 154;
      self.addButton(new GuiButtonNop(self, 102, x, y, 100, 20, "cnpcplus.smithing.open"));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), remap = false, cancellable = true)
   private void cnpcplus$handleSmithingButton(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 102) {
         PacketDistributor.sendToServer(new PacketOpenSmithingGui(-1), new CustomPacketPayload[0]);
         ci.cancel();
      }
   }
}
