package bin.cnpcplus.mixin.drop;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.mainmenu.GuiNPCGlobalMainMenu;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.drop.network.PacketOpenDropGui;

@Mixin(value = GuiNPCGlobalMainMenu.class, remap = false)
public class MixinGuiNPCGlobalMainMenuDrop {
   private static final int BTN_DROP = 104;

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void cnpcplus$addDropButton(CallbackInfo ci) {
      GuiNPCGlobalMainMenu self = (GuiNPCGlobalMainMenu)this;
      int x = self.guiLeft + 285;
      int y = self.guiTop + 10 + 110;
      self.addButton(new GuiButtonNop(self, 104, x, y, 100, 20, "cnpcplus.drop.open"));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), remap = false, cancellable = true)
   private void cnpcplus$handleDropButton(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 104) {
         PacketDistributor.sendToServer(new PacketOpenDropGui(-1), new CustomPacketPayload[0]);
         ci.cancel();
      }
   }
}
