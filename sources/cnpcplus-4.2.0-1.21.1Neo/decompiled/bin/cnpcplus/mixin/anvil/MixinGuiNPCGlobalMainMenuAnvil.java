package bin.cnpcplus.mixin.anvil;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.mainmenu.GuiNPCGlobalMainMenu;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.anvil.network.PacketOpenAnvilGui;

@Mixin(value = GuiNPCGlobalMainMenu.class, remap = false)
public class MixinGuiNPCGlobalMainMenuAnvil {
   private static final int BTN_ANVIL = 103;

   @Inject(method = "init", at = @At("TAIL"), remap = false, require = 1)
   private void cnpcplus$addAnvilButton(CallbackInfo ci) {
      GuiNPCGlobalMainMenu self = (GuiNPCGlobalMainMenu)this;
      int x = self.guiLeft + 285;
      int y = self.guiTop + 10 + 132;
      self.addButton(new GuiButtonNop(self, 103, x, y, 100, 20, "cnpcplus.anvil.open"));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), remap = false, cancellable = true)
   private void cnpcplus$handleAnvilButton(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 103) {
         PacketDistributor.sendToServer(new PacketOpenAnvilGui(-1), new CustomPacketPayload[0]);
         ci.cancel();
      }
   }
}
