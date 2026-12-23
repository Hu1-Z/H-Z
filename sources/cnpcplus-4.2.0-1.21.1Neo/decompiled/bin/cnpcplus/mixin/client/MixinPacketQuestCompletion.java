package bin.cnpcplus.mixin.client;

import noppes.npcs.controllers.QuestController;
import noppes.npcs.packets.client.PacketQuestCompletion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketQuestCompletion.class, remap = false)
public class MixinPacketQuestCompletion {
   @Shadow(remap = false)
   private int id;

   @Inject(method = "handle", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$nullCheck(CallbackInfo ci) {
      if (QuestController.instance.get(this.id) == null) {
         ci.cancel();
      }
   }
}
