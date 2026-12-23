package bin.cnpcplus.mixin.follower;

import bin.cnpcplus.follower.network.PacketFollowerDismiss;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.client.gui.player.GuiNpcFollower;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNpcFollower.class, remap = false)
public class MixinGuiNpcFollowerDismiss {
   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$addDismissButton(CallbackInfo ci) {
      GuiNpcFollower self = (GuiNpcFollower)this;
      self.addButton(new GuiButtonNop(self, 1000, self.guiLeft + 8, self.guiTop + 52, 40, 14, I18n.get("cnpcplus.follower.dismiss", new Object[0])));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$dismiss(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 1000) {
         PacketDistributor.sendToServer(new PacketFollowerDismiss(), new CustomPacketPayload[0]);
         ci.cancel();
      }
   }
}
